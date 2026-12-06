package com.courierflow.controller;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.service.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
/** Публичное отслеживание, справочники и предварительный расчет цены. */
@RestController
@RequestMapping("/api/public")
public class PublicController {
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /** Сервис справочников. */
    private final DirectoryService directories;
    /** Сервис расчета стоимости. */
    private final PricingService pricing;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param orders заказы
     * @param directories справочники
     * @param pricing цены
     */
    public PublicController(OrderService orders,DirectoryService directories,PricingService pricing){this.orders=orders;this.directories=directories;this.pricing=pricing;}
    /**
     * Возвращает обезличенную информацию по трек-номеру.
     *
     * @param tracking трек-номер
     * @return обезличенная история
     */
    @GetMapping("/tracking/{tracking}") public TrackingView tracking(@PathVariable String tracking){return orders.tracking(tracking);}
    /**
     * Возвращает список тарифов доставки.
     *
     * @return активные тарифы
     */
    @GetMapping("/tariffs") public List<TariffView> tariffs(){return directories.tariffs(false);}
    /**
     * Возвращает список зон доставки.
     *
     * @return активные зоны
     */
    @GetMapping("/zones") public List<ZoneView> zones(){return directories.zones(false);}
    /**
     * Возвращает справочник ограничений на отправления.
     *
     * @return ограничения
     */
    @GetMapping("/restrictions") public List<RestrictionView> restrictions(){return directories.restrictions(false);}
    /**
     * Рассчитывает стоимость доставки по параметрам посылки.
     *
     * @param in параметры посылки
     * @return цена
     */
    @PostMapping("/quote") public Map<String,Object> quote(@Valid @RequestBody QuoteInput in){return Map.of("price",pricing.quote(in));}
}
