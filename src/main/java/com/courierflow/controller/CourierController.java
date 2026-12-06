package com.courierflow.controller;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.service.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
/** Рабочая смена курьера, предложения, геолокация и состояния доставки. */
@RestController
@RequestMapping("/api/courier")
public class CourierController {
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /** Сервис статистики. */
    private final StatisticsService stats;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param orders доставки
     * @param stats статистика
     */
    public CourierController(OrderService orders,StatisticsService stats){this.orders=orders;this.stats=stats;}
    /**
     * Возвращает профиль текущего пользователя.
     *
     * @param p сессия
     * @return свой рабочий профиль
     */
    @GetMapping("/me") public CourierView me(Principal p){return orders.myCourier(p.getName());}
    /**
     * Возвращает рабочий кабинет одним запросом.
     * @param p сессия курьера
     * @return профиль, предложение и текущая доставка
     */
    @GetMapping("/dashboard") public CourierDashboard dashboard(Principal p){return orders.dashboard(p.getName());}
    /**
     * Начинает рабочую смену.
     *
     * @param p сессия
     * @return рабочий профиль
     */
    @PostMapping("/shift/start") public CourierView start(Principal p){return orders.shift(p.getName(),true);}
    /**
     * Завершает рабочую смену.
     *
     * @param p сессия
     * @return рабочий профиль
     */
    @PostMapping("/shift/end") public CourierView end(Principal p){return orders.shift(p.getName(),false);}
    /**
     * Обновляет последние известные координаты курьера.
     *
     * @param p сессия
     * @param in координаты
     * @return рабочий профиль
     */
    @PutMapping("/location") public CourierView location(Principal p,@Valid @RequestBody LocationInput in){return orders.location(p.getName(),in);}
    /**
     * Возвращает действующее предложение курьеру, если оно имеется.
     *
     * @param p сессия
     * @return предложение либо null
     */
    @GetMapping("/offer") public Map<String,OfferView> offer(Principal p){var result=new java.util.HashMap<String,OfferView>();result.put("offer",orders.offer(p.getName()));return result;}
    /**
     * Принимает предложение доставки.
     *
     * @param p сессия
     * @param id предложение
     * @return принято ли оно
     */
    @PostMapping("/offers/{id}/accept") public Map<String,Boolean> accept(Principal p,@PathVariable Long id){return Map.of("accepted",orders.respond(p.getName(),id,true));}
    /**
     * Отклоняет предложение доставки.
     *
     * @param p сессия
     * @param id предложение
     * @return принято ли оно
     */
    @PostMapping("/offers/{id}/reject") public Map<String,Boolean> reject(Principal p,@PathVariable Long id){return Map.of("accepted",orders.respond(p.getName(),id,false));}
    /**
     * Изменяет состояние назначенной доставки.
     *
     * @param p сессия
     * @param id заказ
     * @param in состояние
     * @return обновленный заказ
     */
    @PostMapping("/orders/{id}/status") public OrderView status(Principal p,@PathVariable Long id,@Valid @RequestBody StatusInput in){return orders.changeStatus(p.getName(),id,in.status());}
    /**
     * Возвращает личную статистику курьера.
     *
     * @param p сессия
     * @return личная статистика
     */
    @GetMapping("/statistics") public Map<String,Object> statistics(Principal p){return stats.summary(p.getName());}
}
