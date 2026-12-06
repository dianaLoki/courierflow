package com.courierflow.controller;
import com.courierflow.domain.Role;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.security.Principal;
import java.util.*;
/** Администрирование учетных записей, справочников, тарифов и отчетов. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    /** Репозиторий учетных записей или сервис пользователей. */
    private final UserService users;
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /** Сервис справочников. */
    private final DirectoryService dirs;
    /** Сервис статистики. */
    private final StatisticsService stats;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param users пользователи
     * @param orders доставки
     * @param dirs справочники
     * @param stats статистика
     */
    public AdminController(UserService users,OrderService orders,DirectoryService dirs,StatisticsService stats){this.users=users;this.orders=orders;this.dirs=dirs;this.stats=stats;}
    /**
     * Возвращает список учетных записей.
     *
     * @return все пользователи
     */
    @GetMapping("/users") public List<UserView> users(){return users.all();}
    /**
     * Создает учетную запись курьера.
     *
     * @param in данные сотрудника
     * @return новый курьер
     */
    @PostMapping("/couriers") @ResponseStatus(HttpStatus.CREATED) public UserView createCourier(@Valid @RequestBody Registration in){return users.create(in,Role.COURIER);}
    /**
     * Изменяет доступность учетной записи с проверкой ограничений.
     *
     * @param p сессия
     * @param id пользователь
     * @param in состояние
     * @return учетная запись
     */
    @PutMapping("/users/{id}/enabled") public UserView enabled(Principal p,@PathVariable Long id,@Valid @RequestBody EnabledInput in){return users.enabled(p.getName(),id,in.enabled());}
    /**
     * Возвращает рабочие профили курьеров.
     *
     * @return рабочие профили
     */
    @GetMapping("/couriers") public List<CourierView> couriers(){return orders.allCouriers();}
    /**
     * Возвращает список тарифов доставки.
     *
     * @return все тарифы
     */
    @GetMapping("/tariffs") public List<TariffView> tariffs(){return dirs.tariffs(true);}
    /**
     * Создает тариф доставки.
     *
     * @param in данные
     * @return созданный тариф
     */
    @PostMapping("/tariffs") public TariffView addTariff(@Valid @RequestBody TariffInput in){return dirs.saveTariff(null,in);}
    /**
     * Обновляет тариф по идентификатору.
     *
     * @param id тариф
     * @param in данные
     * @return измененный тариф
     */
    @PutMapping("/tariffs/{id}") public TariffView tariff(@PathVariable Long id,@Valid @RequestBody TariffInput in){return dirs.saveTariff(id,in);}
    /**
     * Возвращает список зон доставки.
     *
     * @return все зоны
     */
    @GetMapping("/zones") public List<ZoneView> zones(){return dirs.zones(true);}
    /**
     * Создает зону доставки.
     *
     * @param in данные
     * @return созданная зона
     */
    @PostMapping("/zones") public ZoneView addZone(@Valid @RequestBody ZoneInput in){return dirs.saveZone(null,in);}
    /**
     * Обновляет зону доставки.
     *
     * @param id зона
     * @param in данные
     * @return измененная зона
     */
    @PutMapping("/zones/{id}") public ZoneView zone(@PathVariable Long id,@Valid @RequestBody ZoneInput in){return dirs.saveZone(id,in);}
    /**
     * Возвращает справочник ограничений на отправления.
     *
     * @return все ограничения
     */
    @GetMapping("/restrictions") public List<RestrictionView> restrictions(){return dirs.restrictions(true);}
    /**
     * Создает справочное ограничение.
     *
     * @param in данные
     * @return созданное ограничение
     */
    @PostMapping("/restrictions") public RestrictionView addRestriction(@Valid @RequestBody RestrictionInput in){return dirs.saveRestriction(null,in);}
    /**
     * Обновляет справочное ограничение.
     *
     * @param id ограничение
     * @param in данные
     * @return измененное ограничение
     */
    @PutMapping("/restrictions/{id}") public RestrictionView restriction(@PathVariable Long id,@Valid @RequestBody RestrictionInput in){return dirs.saveRestriction(id,in);}
    /**
     * Возвращает общую статистику системы.
     *
     * @param p сессия
     * @return сводная статистика
     */
    @GetMapping("/statistics") public Map<String,Object> stats(Principal p){return stats.summary(p.getName());}
    /**
     * Формирует отчет о доставках в формате CSV.
     *
     * @param p сессия
     * @return выгружаемый CSV
     */
    @GetMapping("/reports.csv") public ResponseEntity<String> csv(Principal p){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=courierflow-orders.csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(stats.csv(p.getName()));}
}
