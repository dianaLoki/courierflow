package com.courierflow.controller;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.service.OrderService;
import com.courierflow.service.AddressService;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.security.Principal;
/** Просмотр доступных доставок и операции клиента. */
@RestController
@RequestMapping("/api")
public class OrderController {
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /** Сервис поиска подтвержденных адресов. */
    private final AddressService addresses;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param orders сервис заказов
     * @param addresses поиск адресов
     */
    public OrderController(OrderService orders,AddressService addresses){this.orders=orders;this.addresses=addresses;}
    /**
     * Ищет существующие адреса домов в Москве для авторизованного клиента.
     * @param q текст адреса
     * @return список подсказок
     */
    @GetMapping("/client/addresses") public List<AddressView> addresses(@RequestParam String q){return addresses.search(q);}
    /**
     * Возвращает страницу доступных заказов с сортировкой и поиском.
     *
     * @param p сессия
     * @param page номер страницы
     * @param size размер
     * @param sort сортировка
     * @param tracking трек-номер
     * @return страница
     */
    @GetMapping("/orders") public PageView<OrderView> list(Principal p,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="newest") String sort,@RequestParam(required=false) String tracking){return orders.list(p.getName(),page,size,sort,tracking);}
    /**
     * Возвращает детали заказа с учетом прав доступа.
     *
     * @param p сессия
     * @param id заказ
     * @return доступная доставка
     */
    @GetMapping("/orders/{id}") public OrderView detail(Principal p,@PathVariable Long id){return orders.detail(p.getName(),id);}
    /**
     * Создает новую запись с проверкой входных данных.
     *
     * @param p клиент
     * @param in заказ
     * @return созданная доставка
     */
    @PostMapping("/client/orders") @ResponseStatus(HttpStatus.CREATED) public OrderView create(Principal p,@Valid @RequestBody OrderInput in){return orders.create(p.getName(),in);}
    /**
     * Обновляет данные существующей записи.
     *
     * @param p клиент
     * @param id заказ
     * @param in данные
     * @return обновленная доставка
     */
    @PutMapping("/client/orders/{id}") public OrderView edit(Principal p,@PathVariable Long id,@Valid @RequestBody OrderInput in){return orders.edit(p.getName(),id,in);}
    /**
     * Отменяет доставку и освобождает связанные ресурсы.
     *
     * @param p клиент
     * @param id заказ
     * @return отмененная доставка
     */
    @PostMapping("/client/orders/{id}/cancel") public OrderView cancel(Principal p,@PathVariable Long id){return orders.cancel(p.getName(),id);}
}
