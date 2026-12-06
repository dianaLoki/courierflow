package com.courierflow.service;
import com.courierflow.domain.*;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.entity.*;
import com.courierflow.repository.*;
import com.courierflow.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
/** Управляет жизненным циклом заказов, предложениями, рабочими сменами и отслеживанием. */
@Service
public class OrderService {
    /** Доступ к заказам или сервис заказов. */
    private final DeliveryOrderRepository orders;
    /** Доступ к профилям курьеров. */
    private final CourierProfileRepository couriers;
    /** Репозиторий предложений. */
    private final CourierOfferRepository offers;
    /** Репозиторий истории состояний. */
    private final OrderStatusHistoryRepository history;
    /** Репозиторий учетных записей или сервис пользователей. */
    private final UserAccountRepository users;
    /** Сервис учетных записей. */
    private final UserService accounts;
    /** Сервис расчета стоимости. */
    private final PricingService pricing;
    /** Сервис выбора курьера. */
    private final AssignmentService assignment;
    /** Блокировка изменения рабочего процесса. */
    private final WorkflowLock lock;
    /** Сервис проверки адресов. */
    private final AddressService addresses;
    /** Часы приложения. */
    private final Clock clock;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param orders заказы
     * @param couriers курьеры
     * @param offers предложения
     * @param history история
     * @param users учетные записи
     * @param accounts профили
     * @param pricing цены
     * @param assignment подбор
     * @param lock блокировка
     * @param addresses сервис адресов
     * @param clock часы
     */
    public OrderService(DeliveryOrderRepository orders,CourierProfileRepository couriers,CourierOfferRepository offers,OrderStatusHistoryRepository history,
        UserAccountRepository users,UserService accounts,PricingService pricing,AssignmentService assignment,WorkflowLock lock,Clock clock,AddressService addresses){
        this.orders=orders;this.couriers=couriers;this.offers=offers;this.history=history;this.users=users;this.accounts=accounts;this.pricing=pricing;this.assignment=assignment;this.lock=lock;this.clock=clock;this.addresses=addresses;
    }
    /**
     * Загружает заказ по идентификатору.
     *
     * @param id идентификатор
     * @return заказ
     */
    private DeliveryOrder order(Long id){return orders.findById(id).orElseThrow(ApiException::missing);}
    /**
     * Загружает рабочий профиль текущего курьера.
     *
     * @param email имя сессии
     * @return профиль действующего курьера
     */
    private CourierProfile courier(String email){return couriers.findByUserId(accounts.current(email).getId()).orElseThrow(ApiException::forbidden);}
    /**
     * Загружает профиль курьера по идентификатору.
     *
     * @param id идентификатор
     * @return профиль курьера
     */
    private CourierProfile courierById(Long id){return couriers.findById(id).orElseThrow(ApiException::missing);}
    /**
     * Проверяет принадлежность заказа клиенту.
     *
     * @param email имя сессии
     * @param id заказ
     * @return заказ клиента с проверкой владельца
     */
    private DeliveryOrder owned(String email,Long id){var o=order(id);if(!Objects.equals(o.getClientId(),accounts.current(email).getId()))throw ApiException.forbidden();return o;}
    /**
     * Изменяет состояние заказа и сохраняет историю перехода.
     *
     * @param o заказ
     * @param next целевое состояние
     * @param actor инициатор, null для системы
     * @param now время
     */
    private void transition(DeliveryOrder o,OrderStatus next,Long actor,Instant now){
        var old=o.getStatus();if(old==next)return;o.setStatus(next);o.setUpdatedAt(now);if(BusinessRules.terminal(next))o.setCompletedAt(now);orders.save(o);
        OrderStatusHistory h=new OrderStatusHistory();h.setOrderId(o.getId());h.setOldStatus(old);h.setNewStatus(next);h.setChangedAt(now);h.setChangedBy(actor);history.save(h);
    }
    /**
     * Проверяет полноту и конечность пары координат.
     *
     * @param a широта
     * @param b долгота
     */
    private void validatePair(Double a,Double b){if((a==null)!=(b==null) || (a!=null && (!Double.isFinite(a)||!Double.isFinite(b))))throw ApiException.bad("Укажите обе координаты точки или оставьте обе пустыми");}
    /**
     * Заполняет данные заказа и рассчитывает стоимость.
     *
     * @param o заказ
     * @param in параметры
     * @param now время
     */
    private void fill(DeliveryOrder o,OrderInput in,Instant now){
        validatePair(in.pickupLatitude(),in.pickupLongitude());validatePair(in.dropoffLatitude(),in.dropoffLongitude());
        if(in.requestedDeliveryAt()!=null && !in.requestedDeliveryAt().isAfter(now))throw ApiException.bad("Выберите будущее время доставки");
        var pickup=addresses.require(in.senderAddress());var dropoff=addresses.require(in.recipientAddress());
        var p=in.parcel();o.setPrice(pricing.quote(p));o.setTariffId(p.tariffId());o.setZoneId(p.zoneId());o.setExpress(pricing.tariff(p.tariffId()).isExpress());
        o.setWeight(p.weight());o.setLength(p.length());o.setWidth(p.width());o.setHeight(p.height());
        o.setSenderName(in.senderName().trim());o.setSenderPhone(in.senderPhone().trim());o.setSenderAddress(pickup.address());
        o.setRecipientName(in.recipientName().trim());o.setRecipientPhone(in.recipientPhone().trim());o.setRecipientAddress(dropoff.address());
        o.setPickupLatitude(pickup.latitude());o.setPickupLongitude(pickup.longitude());o.setDropoffLatitude(dropoff.latitude());o.setDropoffLongitude(dropoff.longitude());
        o.setComment(in.comment());o.setRequestedDeliveryAt(in.requestedDeliveryAt());o.setUpdatedAt(now);
    }
    /**
     * Создает заказ, рассчитывает стоимость и запускает подбор курьера при необходимости.
     *
     * @param email имя сессии
     * @param in данные заказа
     * @return созданная доставка
     * @throws ApiException при некорректных данных заказа или недоступном тарифе
     */
    @Transactional public OrderView create(String email,OrderInput in){
        lock.acquire();var now=clock.instant();var u=accounts.current(email);DeliveryOrder o=new DeliveryOrder();o.setClientId(u.getId());
        o.setTrackingNumber("CF-"+UUID.randomUUID().toString().replace("-","").toUpperCase(Locale.ROOT));o.setCreatedAt(now);fill(o,in,now);
        transition(o,BusinessRules.due(o.getRequestedDeliveryAt(),now)?OrderStatus.SEARCHING_COURIER:OrderStatus.SCHEDULED,u.getId(),now);dispatch(now);return view(o,true);
    }
    /**
     * Обновляет данные существующей записи.
     *
     * @param email имя сессии
     * @param id заказ
     * @param in измененные данные
     * @return обновленная доставка
     * @throws ApiException если заказ недоступен, уже принят курьером или данные некорректны
     */
    @Transactional public OrderView edit(String email,Long id,OrderInput in){
        lock.acquire();var now=clock.instant();var o=owned(email,id);if(!BusinessRules.editable(o.getStatus()))throw ApiException.conflict("Заказ уже принят курьером");
        fill(o,in,now);withdraw(o,now);transition(o,BusinessRules.due(o.getRequestedDeliveryAt(),now)?OrderStatus.SEARCHING_COURIER:OrderStatus.SCHEDULED,o.getClientId(),now);orders.save(o);dispatch(now);return view(o,true);
    }
    /**
     * Отменяет доставку и освобождает связанные ресурсы.
     *
     * @param email имя сессии
     * @param id заказ
     * @return отмененная доставка
     * @throws ApiException если заказ не принадлежит клиенту или отмена недоступна
     */
    @Transactional public OrderView cancel(String email,Long id){
        lock.acquire();var now=clock.instant();var o=owned(email,id);if(!BusinessRules.cancellable(o.getStatus()))throw ApiException.conflict("Отмена недоступна на текущем этапе");
        withdraw(o,now);transition(o,OrderStatus.CANCELLED,o.getClientId(),now);releaseAssigned(o);dispatch(now);return view(o,true);
    }
    /**
     * Отзывает не принятое предложение при редактировании или отмене.
     * @param o заказ
     * @param now время
     */
    private void withdraw(DeliveryOrder o,Instant now){offers.findByOrderIdAndStatus(o.getId(),OfferStatus.PENDING).ifPresent(f->{f.setStatus(OfferStatus.CANCELLED);f.setRespondedAt(now);offers.save(f);var c=courierById(f.getCourierId());c.setStatus(CourierStatus.AVAILABLE);couriers.save(c);});offers.flush();}
    /**
     * Освобождает назначенного курьера после завершения заказа.
     * @param o заказ
     */
    private void releaseAssigned(DeliveryOrder o){if(o.getCourierId()!=null){var c=courierById(o.getCourierId());c.setStatus(CourierStatus.AVAILABLE);couriers.save(c);}}
    /**
     * Начинает или завершает рабочую смену курьера.
     *
     * @param email имя курьера
     * @param start начать или завершить смену
     * @return профиль
     * @throws ApiException если переход рабочего состояния запрещен
     */
    @Transactional public CourierView shift(String email,boolean start){
        lock.acquire();var c=courier(email);var now=clock.instant();if(start){if(c.getStatus()!=CourierStatus.OFFLINE)throw ApiException.conflict("Смена уже открыта");c.setStatus(CourierStatus.AVAILABLE);c.setShiftStartedAt(now);}else{
            if(c.getStatus()!=CourierStatus.AVAILABLE)throw ApiException.conflict("Завершить смену можно только без активного заказа или предложения");c.setStatus(CourierStatus.OFFLINE);c.setShiftStartedAt(null);c.setLatitude(null);c.setLongitude(null);c.setLocationUpdatedAt(null);
        }couriers.save(c);dispatch(now);return courierView(c);
    }
    /**
     * Обновляет последние известные координаты курьера.
     *
     * @param email имя сессии
     * @param in координаты
     * @return рабочий профиль
     * @throws ApiException если смена не начата или координаты некорректны
     */
    @Transactional public CourierView location(String email,LocationInput in){lock.acquire();var c=courier(email);if(c.getStatus()==CourierStatus.OFFLINE)throw ApiException.conflict("Начните рабочую смену");validatePair(in.latitude(),in.longitude());c.setLatitude(in.latitude());c.setLongitude(in.longitude());c.setLocationUpdatedAt(clock.instant());return courierView(couriers.save(c));}
    /**
     * Обрабатывает принятие или отклонение предложения курьером.
     *
     * @param email имя курьера
     * @param id предложение
     * @param accept решение
     * @return принято ли предложение
     * @throws ApiException если предложение чужое, отсутствует или истекло
     */
    @Transactional public boolean respond(String email,Long id,boolean accept){
        lock.acquire();var now=clock.instant();var c=courier(email);var f=offers.findById(id).orElseThrow(ApiException::missing);
        if(!Objects.equals(f.getCourierId(),c.getId()))throw ApiException.forbidden();
        if(f.getStatus()!=OfferStatus.PENDING || !f.getExpiresAt().isAfter(now))throw ApiException.conflict("Предложение уже недоступно");
        var o=order(f.getOrderId());if(o.getStatus()!=OrderStatus.AWAITING_ACCEPTANCE || c.getStatus()!=CourierStatus.RESERVED)throw ApiException.conflict("Предложение уже недоступно");
        f.setStatus(accept?OfferStatus.ACCEPTED:OfferStatus.REJECTED);f.setRespondedAt(now);offers.saveAndFlush(f);
        c.setStatus(accept?CourierStatus.BUSY:CourierStatus.AVAILABLE);couriers.save(c);
        if(accept){o.setCourierId(c.getId());transition(o,OrderStatus.COURIER_ASSIGNED,c.getUserId(),now);}else transition(o,OrderStatus.SEARCHING_COURIER,c.getUserId(),now);
        dispatch(now);return accept;
    }
    /**
     * Проверяет и выполняет переход состояния доставки.
     *
     * @param email имя курьера
     * @param id заказ
     * @param next состояние
     * @return обновленная доставка
     * @throws ApiException если заказ не назначен курьеру или переход запрещен
     */
    @Transactional public OrderView changeStatus(String email,Long id,OrderStatus next){
        lock.acquire();var c=courier(email);var o=order(id);if(!Objects.equals(o.getCourierId(),c.getId()))throw ApiException.forbidden();
        if(!BusinessRules.courierTransition(o.getStatus(),next))throw ApiException.conflict("Недопустимый переход статуса");
        var now=clock.instant();transition(o,next,c.getUserId(),now);if(BusinessRules.terminal(next))releaseAssigned(o);dispatch(now);return view(o,false);
    }
    /** Выполняет один проход очереди внутри транзакции. */
    @Transactional public void tick(){lock.acquire();dispatch(clock.instant());}
    /**
     * Истекающие предложения, запланированные заказы и автоматический подбор.
     * @param now текущее время
     */
    private void dispatch(Instant now){
        orders.flush();couriers.flush();offers.flush();
        for(var f:offers.findByStatus(OfferStatus.PENDING)){
            if(f.getExpiresAt().isAfter(now))continue;
            f.setStatus(OfferStatus.EXPIRED);f.setRespondedAt(now);offers.save(f);var c=courierById(f.getCourierId());c.setStatus(CourierStatus.AVAILABLE);couriers.save(c);transition(order(f.getOrderId()),OrderStatus.SEARCHING_COURIER,null,now);
        }
        offers.flush();orders.flush();couriers.flush();
        for(var o:orders.findByStatus(OrderStatus.SCHEDULED))if(BusinessRules.due(o.getRequestedDeliveryAt(),now))transition(o,OrderStatus.SEARCHING_COURIER,null,now);
        orders.flush();
        var waiting=new ArrayList<>(orders.findByStatus(OrderStatus.SEARCHING_COURIER));
        waiting.sort(Comparator.<DeliveryOrder>comparingInt(o->o.getCreatedAt().isBefore(now.minusSeconds(900))?0:o.isExpress()?1:2).thenComparing(DeliveryOrder::getCreatedAt).thenComparing(DeliveryOrder::getId));
        var available=new ArrayList<>(couriers.findAll().stream().filter(c->c.getStatus()==CourierStatus.AVAILABLE && users.findById(c.getUserId()).map(UserAccount::isEnabled).orElse(false)).toList());
        if(available.isEmpty())return;
        var all=orders.findAll();
        for(var o:waiting){
            // Не повторяем отказ или истечение одному курьеру в течение пяти минут.
            Set<Long> skipped=new HashSet<>();for(var f:offers.findByOrderId(o.getId()))if((f.getStatus()==OfferStatus.REJECTED || f.getStatus()==OfferStatus.EXPIRED) && f.getRespondedAt()!=null && f.getRespondedAt().isAfter(now.minusSeconds(300)))skipped.add(f.getCourierId());
            var candidate=assignment.choose(o,available.stream().filter(c->!skipped.contains(c.getId())).toList(),all,now);
            if(candidate.isEmpty())continue;var c=candidate.get();
            CourierOffer f=new CourierOffer();f.setOrderId(o.getId());f.setCourierId(c.getId());f.setStatus(OfferStatus.PENDING);f.setCreatedAt(now);f.setExpiresAt(now.plusSeconds(120));offers.save(f);
            c.setStatus(CourierStatus.RESERVED);c.setLastAssignmentAt(now);couriers.save(c);transition(o,OrderStatus.AWAITING_ACCEPTANCE,null,now);available.remove(c);if(available.isEmpty())break;
        }
    }
    /**
     * Формирует хронологию состояний заказа.
     *
     * @param o заказ
     * @return открытая история без имен и внутренних идентификаторов
     */
    private List<HistoryView> history(DeliveryOrder o){
        return TrackingHistory.simplify(history.findByOrderIdOrderByChangedAtAscIdAsc(o.getId()).stream().map(h->new HistoryView(h.getNewStatus(),h.getChangedAt())).toList());
    }
    /**
     * Возвращает обезличенную информацию по трек-номеру.
     *
     * @param tracking трек-номер
     * @return публичная информация
     * @throws ApiException если отправление с таким трек-номером не найдено
     */
    @Transactional(readOnly=true) public TrackingView tracking(String tracking){var o=orders.findByTrackingNumber(tracking.trim().toUpperCase(Locale.ROOT)).orElseThrow(ApiException::missing);return new TrackingView(o.getTrackingNumber(),TrackingHistory.publicStatus(o.getStatus()),history(o));}
    /**
     * Формирует представление рабочего профиля курьера.
     *
     * @param c профиль
     * @return представление курьера
     */
    private CourierView courierView(CourierProfile c){var u=users.findById(c.getUserId()).orElseThrow(ApiException::missing);return new CourierView(c.getId(),c.getUserId(),u.getFullName(),c.getStatus(),c.getShiftStartedAt(),c.getLatitude(),c.getLongitude(),c.getLocationUpdatedAt());}
    /**
     * Возвращает рабочий профиль текущего курьера.
     *
     * @param email имя сессии
     * @return рабочий профиль
     */
    public CourierView myCourier(String email){return courierView(courier(email));}
    /**
     * Возвращает список рабочих профилей курьеров.
     *
     * @return все профили курьеров
     */
    public List<CourierView> allCouriers(){return couriers.findAll().stream().map(this::courierView).toList();}
    /**
     * Возвращает действующее предложение курьеру, если оно имеется.
     *
     * @param email имя сессии
     * @return активное предложение либо null
     */
    @Transactional(readOnly=true) public OfferView offer(String email){var c=courier(email);return offers.findByCourierIdAndStatus(c.getId(),OfferStatus.PENDING).filter(f->f.getExpiresAt().isAfter(clock.instant())).map(f->{var o=order(f.getOrderId());return new OfferView(f.getId(),o.getId(),o.getTrackingNumber(),o.getSenderAddress(),o.getRecipientAddress(),o.getWeight(),o.getPrice(),o.isExpress(),f.getExpiresAt());}).orElse(null);}
    /**
     * Получает согласованный снимок кабинета курьера без зависимости от страниц списка.
     * @param email имя сессии
     * @return профиль, неистекшее предложение и активный заказ
     */
    @Transactional(readOnly=true, isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public CourierDashboard dashboard(String email){
        var c=courier(email);
        var active=orders.findByCourierId(c.getId()).stream().filter(o->!BusinessRules.terminal(o.getStatus())).findFirst().orElse(null);
        return new CourierDashboard(courierView(c),offer(email),active==null?null:view(active,false));
    }
    /**
     * Преобразует сущность в представление для API.
     *
     * @param o заказ
     * @param includeLocation разрешено ли раскрывать текущую геопозицию
     * @return закрытое представление
     */
    private OrderView view(DeliveryOrder o,boolean includeLocation){
        CourierProfile c=o.getCourierId()==null?null:couriers.findById(o.getCourierId()).orElse(null);
        String name=c==null?null:users.findById(c.getUserId()).map(UserAccount::getFullName).orElse(null);
        boolean geo=includeLocation && c!=null && !BusinessRules.terminal(o.getStatus());
        return new OrderView(o.getId(),o.getTrackingNumber(),o.getClientId(),o.getCourierId(),name,o.getTariffId(),o.getZoneId(),o.getSenderName(),o.getSenderPhone(),o.getSenderAddress(),o.getRecipientName(),o.getRecipientPhone(),o.getRecipientAddress(),o.getPickupLatitude(),o.getPickupLongitude(),o.getDropoffLatitude(),o.getDropoffLongitude(),geo?c.getLatitude():null,geo?c.getLongitude():null,geo?c.getLocationUpdatedAt():null,o.getWeight(),o.getLength(),o.getWidth(),o.getHeight(),o.getPrice(),o.getComment(),o.getStatus(),o.isExpress(),o.getRequestedDeliveryAt(),o.getCreatedAt(),o.getCompletedAt(),history(o));
    }
    /**
     * Возвращает детали заказа с учетом прав доступа.
     *
     * @param email имя сессии
     * @param id заказ
     * @return заказ после проверки доступа
     * @throws ApiException если заказ отсутствует или недоступен пользователю
     */
    @Transactional(readOnly=true) public OrderView detail(String email,Long id){var u=accounts.current(email);var o=order(id);if(u.getRole()==Role.CLIENT&&!Objects.equals(o.getClientId(),u.getId()))throw ApiException.forbidden();if(u.getRole()==Role.COURIER&&!Objects.equals(o.getCourierId(),courier(email).getId()))throw ApiException.forbidden();return view(o,u.getRole()!=Role.COURIER);}
    /**
     * Выбирает заказы, доступные текущему пользователю.
     *
     * @param email имя сессии
     * @return разрешенные заказы
     */
    private List<DeliveryOrder> visible(String email){var u=accounts.current(email);return switch(u.getRole()){case CLIENT->orders.findByClientId(u.getId());case COURIER->orders.findByCourierId(courier(email).getId());case ADMIN->orders.findAll();};}
    /**
     * Сортировка и постраничное отображение учебного набора заказов.
     * @param email имя сессии
     * @param page номер страницы
     * @param size размер
     * @param sort ключ сортировки
     * @param tracking трек-номер
     * @return страница
     * @throws ApiException если параметры страницы или сортировки некорректны
     */
    @Transactional(readOnly=true) public PageView<OrderView> list(String email,int page,int size,String sort,String tracking){
        if(page<0||size<1||size>100)throw ApiException.bad("Некорректная страница");
        Comparator<DeliveryOrder> comparator=switch(sort){case "oldest"->Comparator.comparing(DeliveryOrder::getCreatedAt);case "priceAsc"->Comparator.comparing(DeliveryOrder::getPrice);case "priceDesc"->Comparator.comparing(DeliveryOrder::getPrice).reversed();case "newest"->Comparator.comparing(DeliveryOrder::getCreatedAt).reversed();default->throw ApiException.bad("Неизвестная сортировка");};
        var filtered=visible(email).stream().filter(o->tracking==null||tracking.isBlank()||o.getTrackingNumber().equalsIgnoreCase(tracking.trim())).sorted(comparator.thenComparing(DeliveryOrder::getId)).toList();
        long offset=(long)page*size;int from=(int)Math.min(offset,filtered.size()),to=Math.min(from+size,filtered.size());
        boolean geo=accounts.current(email).getRole()!=Role.COURIER;return new PageView<>(filtered.subList(from,to).stream().map(o->view(o,geo)).toList(),page,size,filtered.size());
    }
    /**
     * Возвращает доступные заказы для вычисления статистики.
     *
     * @param email имя сессии
     * @return доступные заказы для статистики
     */
    @Transactional(readOnly=true) public List<DeliveryOrder> statisticsOrders(String email){return visible(email);}
}
