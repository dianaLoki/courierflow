package com.courierflow.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import com.courierflow.domain.*;
/** Контракты REST API. Сущности JPA не передаются клиенту. */
public final class ApiModels {
    /** Запрещает создание экземпляра контейнера контрактов. */
    private ApiModels() {}
    /**
     * Данные регистрации.
     * @param email электронная почта
     * @param password пароль
     * @param fullName имя пользователя
     * @param phone телефон
     */
    public record Registration(@NotBlank @Email @Size(max=160) String email,@NotBlank @Size(min=8,max=64) String password,@NotBlank @Size(max=120) String fullName,@NotBlank @Size(max=30) String phone) {}
    /**
     * Изменяемые поля профиля.
     * @param fullName имя пользователя
     * @param phone телефон
     */
    public record ProfileInput(@NotBlank @Size(max=120) String fullName,@NotBlank @Size(max=30) String phone) {}
    /**
     * Запрос на смену пароля.
     * @param oldPassword текущий пароль
     * @param newPassword новый пароль
     */
    public record PasswordInput(@NotBlank String oldPassword,@NotBlank @Size(min=8,max=64) String newPassword) {}
    /**
     * Представление пользователя без хеша пароля.
     * @param id идентификатор записи
     * @param email электронная почта
     * @param fullName имя пользователя
     * @param phone телефон
     * @param role роль пользователя
     * @param enabled признак доступности учетной записи
     */
    public record UserView(Long id,String email,String fullName,String phone,Role role,boolean enabled) {}
    /**
     * Запрос расчета цены. Все размеры указаны в сантиметрах, вес в килограммах.
     * @param weight вес в килограммах
     * @param length длина в сантиметрах
     * @param width ширина в сантиметрах
     * @param height высота в сантиметрах
     * @param tariffId идентификатор тарифа
     * @param zoneId идентификатор зоны
     */
    public record QuoteInput(@NotNull @DecimalMin("0.01") @DecimalMax("30") @Digits(integer=2,fraction=2) BigDecimal weight,
        @NotNull @DecimalMin("0.01") @DecimalMax("150") @Digits(integer=3,fraction=2) BigDecimal length,
        @NotNull @DecimalMin("0.01") @DecimalMax("150") @Digits(integer=3,fraction=2) BigDecimal width,
        @NotNull @DecimalMin("0.01") @DecimalMax("150") @Digits(integer=3,fraction=2) BigDecimal height,
        @NotNull Long tariffId,@NotNull Long zoneId) {}
    /**
     * Подтвержденный адрес дома в Москве.
     * @param address нормализованный адрес
     * @param latitude широта
     * @param longitude долгота
     */
    public record AddressView(String address,double latitude,double longitude) {}
    /**
     * Согласованный снимок рабочего кабинета курьера.
     * @param courier рабочий профиль
     * @param offer действующее предложение либо null
     * @param active текущий заказ либо null
     */
    public record CourierDashboard(CourierView courier,OfferView offer,OrderView active) {}
    /**
     * Данные заказа. Координаты определяет сервер по подтвержденным адресам; переданные координаты проверяются на полноту пары, но не используются для хранения.
     * @param parcel параметры посылки и тарифа
     * @param senderName имя отправителя
     * @param senderPhone телефон отправителя
     * @param senderAddress адрес отправления
     * @param recipientName имя получателя
     * @param recipientPhone телефон получателя
     * @param recipientAddress адрес получения
     * @param pickupLatitude широта точки отправления
     * @param pickupLongitude долгота точки отправления
     * @param dropoffLatitude широта точки получения
     * @param dropoffLongitude долгота точки получения
     * @param comment комментарий к заказу
     * @param requestedDeliveryAt желаемое время доставки, либо null
     */
    public record OrderInput(@NotNull @jakarta.validation.Valid QuoteInput parcel,
        @NotBlank @Size(max=120) String senderName,@NotBlank @Size(max=30) String senderPhone,@NotBlank @Size(max=300) String senderAddress,
        @NotBlank @Size(max=120) String recipientName,@NotBlank @Size(max=30) String recipientPhone,@NotBlank @Size(max=300) String recipientAddress,
        @DecimalMin("-90") @DecimalMax("90") Double pickupLatitude,@DecimalMin("-180") @DecimalMax("180") Double pickupLongitude,
        @DecimalMin("-90") @DecimalMax("90") Double dropoffLatitude,@DecimalMin("-180") @DecimalMax("180") Double dropoffLongitude,
        @Size(max=1000) String comment,Instant requestedDeliveryAt) {}
    /**
     * Запрос изменения состояния доставки.
     * @param status текущее или запрашиваемое состояние
     */
    public record StatusInput(@NotNull OrderStatus status) {}
    /**
     * Координаты курьера, полученные с его согласия.
     * @param latitude широта
     * @param longitude долгота
     */
    public record LocationInput(@NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,@NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
    /**
     * Запрос активации или отключения учетной записи.
     * @param enabled признак доступности учетной записи
     */
    public record EnabledInput(@NotNull Boolean enabled) {}
    /**
     * Данные редактирования тарифа.
     * @param name название
     * @param basePrice базовая цена
     * @param pricePerKg цена за килограмм
     * @param urgencyCoefficient коэффициент срочности
     * @param express признак экспресс-доставки
     * @param active признак активности
     */
    public record TariffInput(@NotBlank @Size(max=100) String name,@NotNull @DecimalMin("0") @DecimalMax("100000") @Digits(integer=6,fraction=2) BigDecimal basePrice,
        @NotNull @DecimalMin("0") @DecimalMax("10000") @Digits(integer=5,fraction=2) BigDecimal pricePerKg,@NotNull @DecimalMin("0.01") @DecimalMax("10") @Digits(integer=2,fraction=2) BigDecimal urgencyCoefficient,boolean express,boolean active) {}
    /**
     * Данные редактирования зоны.
     * @param name название
     * @param description справочное описание
     * @param surcharge доплата за зону
     * @param active признак активности
     */
    public record ZoneInput(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=500) String description,@NotNull @DecimalMin("0") @DecimalMax("100000") @Digits(integer=6,fraction=2) BigDecimal surcharge,boolean active) {}
    /**
     * Данные справочного ограничения.
     * @param name название
     * @param description справочное описание
     * @param active признак активности
     */
    public record RestrictionInput(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=500) String description,boolean active) {}
    /**
     * Не содержащая персональных данных история состояния.
     * @param status текущее или запрашиваемое состояние
     * @param changedAt время изменения состояния
     */
    public record HistoryView(OrderStatus status,Instant changedAt) {}
    /**
     * Публичное представление доставки.
     * @param trackingNumber уникальный трек-номер
     * @param status текущее или запрашиваемое состояние
     * @param history история статусов
     */
    public record TrackingView(String trackingNumber,OrderStatus status,java.util.List<HistoryView> history) {}
    /**
     * Рабочее состояние и последнее местоположение курьера.
     * @param id идентификатор записи
     * @param userId идентификатор учетной записи
     * @param fullName имя пользователя
     * @param status текущее или запрашиваемое состояние
     * @param shiftStartedAt время начала смены
     * @param latitude широта
     * @param longitude долгота
     * @param locationUpdatedAt время получения координат
     */
    public record CourierView(Long id,Long userId,String fullName,CourierStatus status,Instant shiftStartedAt,Double latitude,Double longitude,Instant locationUpdatedAt) {}
    /**
     * Представление тарифа.
     * @param id идентификатор записи
     * @param name название
     * @param basePrice базовая цена
     * @param pricePerKg цена за килограмм
     * @param urgencyCoefficient коэффициент срочности
     * @param express признак экспресс-доставки
     * @param active признак активности
     */
    public record TariffView(Long id,String name,BigDecimal basePrice,BigDecimal pricePerKg,BigDecimal urgencyCoefficient,boolean express,boolean active) {}
    /**
     * Представление зоны.
     * @param id идентификатор записи
     * @param name название
     * @param description справочное описание
     * @param surcharge доплата за зону
     * @param active признак активности
     */
    public record ZoneView(Long id,String name,String description,BigDecimal surcharge,boolean active) {}
    /**
     * Представление справочного ограничения.
     * @param id идентификатор записи
     * @param name название
     * @param description справочное описание
     * @param active признак активности
     */
    public record RestrictionView(Long id,String name,String description,boolean active) {}
    /**
     * Закрытое представление заказа для уполномоченных пользователей.
     * @param id идентификатор записи
     * @param trackingNumber уникальный трек-номер
     * @param clientId идентификатор клиента
     * @param courierId идентификатор профиля курьера
     * @param courierName имя назначенного курьера
     * @param tariffId идентификатор тарифа
     * @param zoneId идентификатор зоны
     * @param senderName имя отправителя
     * @param senderPhone телефон отправителя
     * @param senderAddress адрес отправления
     * @param recipientName имя получателя
     * @param recipientPhone телефон получателя
     * @param recipientAddress адрес получения
     * @param pickupLatitude широта точки отправления
     * @param pickupLongitude долгота точки отправления
     * @param dropoffLatitude широта точки получения
     * @param dropoffLongitude долгота точки получения
     * @param courierLatitude последняя известная широта курьера
     * @param courierLongitude последняя известная долгота курьера
     * @param locationUpdatedAt время получения координат
     * @param weight вес в килограммах
     * @param length длина в сантиметрах
     * @param width ширина в сантиметрах
     * @param height высота в сантиметрах
     * @param price расчетная стоимость
     * @param comment комментарий к заказу
     * @param status текущее или запрашиваемое состояние
     * @param express признак экспресс-доставки
     * @param requestedDeliveryAt желаемое время доставки, либо null
     * @param createdAt время создания
     * @param completedAt время завершения
     * @param history история статусов
     */
    public record OrderView(Long id,String trackingNumber,Long clientId,Long courierId,String courierName,Long tariffId,Long zoneId,
        String senderName,String senderPhone,String senderAddress,String recipientName,String recipientPhone,String recipientAddress,
        Double pickupLatitude,Double pickupLongitude,Double dropoffLatitude,Double dropoffLongitude,
        Double courierLatitude,Double courierLongitude,Instant locationUpdatedAt,BigDecimal weight,BigDecimal length,BigDecimal width,BigDecimal height,
        BigDecimal price,String comment,OrderStatus status,boolean express,Instant requestedDeliveryAt,Instant createdAt,Instant completedAt,java.util.List<HistoryView> history) {}
    /**
     * Страница списка.
     * @param <T> тип элемента страницы
     * @param items элементы страницы
     * @param page номер страницы с нуля
     * @param size размер страницы
     * @param total общее число элементов
     */
    public record PageView<T>(java.util.List<T> items,int page,int size,long total) {}
    /**
     * Предложение курьеру. До принятия контакты не раскрываются.
     * @param id идентификатор записи
     * @param orderId идентификатор заказа
     * @param trackingNumber уникальный трек-номер
     * @param senderAddress адрес отправления
     * @param recipientAddress адрес получения
     * @param weight вес в килограммах
     * @param price расчетная стоимость
     * @param express признак экспресс-доставки
     * @param expiresAt крайний срок ответа
     */
    public record OfferView(Long id,Long orderId,String trackingNumber,String senderAddress,String recipientAddress,BigDecimal weight,BigDecimal price,boolean express,Instant expiresAt) {}
}
