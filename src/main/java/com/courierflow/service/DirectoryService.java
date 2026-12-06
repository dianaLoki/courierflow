package com.courierflow.service;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.entity.*;
import com.courierflow.repository.*;
import com.courierflow.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
/** Управление тарифами, зонами и справочником ограничений. */
@Service
public class DirectoryService {
    /** Репозиторий тарифов. */
    private final TariffRepository tariffs;
    /** Репозиторий зон. */
    private final DeliveryZoneRepository zones;
    /** Репозиторий ограничений. */
    private final ShipmentRestrictionRepository restrictions;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param tariffs тарифы
     * @param zones зоны
     * @param restrictions ограничения
     */
    public DirectoryService(TariffRepository tariffs,DeliveryZoneRepository zones,ShipmentRestrictionRepository restrictions){this.tariffs=tariffs;this.zones=zones;this.restrictions=restrictions;}
    /**
     * Возвращает список тарифов доставки.
     *
     * @param all включить неактивные
     * @return тарифы
     */
    public List<TariffView> tariffs(boolean all){return (all?tariffs.findAll():tariffs.findByActiveTrueOrderByIdAsc()).stream().map(this::tariffView).toList();}
    /**
     * Возвращает список зон доставки.
     *
     * @param all включить неактивные
     * @return зоны
     */
    public List<ZoneView> zones(boolean all){return (all?zones.findAll():zones.findByActiveTrueOrderByIdAsc()).stream().map(this::zoneView).toList();}
    /**
     * Возвращает справочник ограничений на отправления.
     *
     * @param all включить неактивные
     * @return ограничения
     */
    public List<RestrictionView> restrictions(boolean all){return (all?restrictions.findAll():restrictions.findByActiveTrueOrderByIdAsc()).stream().map(this::restrictionView).toList();}
    /**
     * Преобразует тариф в DTO.
     *
     * @param t сущность
     * @return DTO
     */
    private TariffView tariffView(Tariff t){return new TariffView(t.getId(),t.getName(),t.getBasePrice(),t.getPricePerKg(),t.getUrgencyCoefficient(),t.isExpress(),t.isActive());}
    /**
     * Преобразует зону доставки в DTO.
     *
     * @param z сущность
     * @return DTO
     */
    private ZoneView zoneView(DeliveryZone z){return new ZoneView(z.getId(),z.getName(),z.getDescription(),z.getSurcharge(),z.isActive());}
    /**
     * Преобразует ограничение в DTO.
     *
     * @param r сущность
     * @return DTO
     */
    private RestrictionView restrictionView(ShipmentRestriction r){return new RestrictionView(r.getId(),r.getName(),r.getDescription(),r.isActive());}
    /**
     * Создает или обновляет тариф.
     *
     * @param id идентификатор или null
     * @param in параметры
     * @return сохраненный тариф
     */
    @Transactional public TariffView saveTariff(Long id,TariffInput in){var t=id==null?new Tariff():tariffs.findById(id).orElseThrow(ApiException::missing);t.setName(in.name());t.setBasePrice(in.basePrice());t.setPricePerKg(in.pricePerKg());t.setUrgencyCoefficient(in.urgencyCoefficient());t.setExpress(in.express());t.setActive(in.active());return tariffView(tariffs.save(t));}
    /**
     * Создает или обновляет зону доставки.
     *
     * @param id идентификатор или null
     * @param in параметры
     * @return сохраненная зона
     */
    @Transactional public ZoneView saveZone(Long id,ZoneInput in){var z=id==null?new DeliveryZone():zones.findById(id).orElseThrow(ApiException::missing);z.setName(in.name());z.setDescription(in.description());z.setSurcharge(in.surcharge());z.setActive(in.active());return zoneView(zones.save(z));}
    /**
     * Создает или обновляет ограничение отправлений.
     *
     * @param id идентификатор или null
     * @param in параметры
     * @return сохраненное ограничение
     */
    @Transactional public RestrictionView saveRestriction(Long id,RestrictionInput in){var r=id==null?new ShipmentRestriction():restrictions.findById(id).orElseThrow(ApiException::missing);r.setName(in.name());r.setDescription(in.description());r.setActive(in.active());return restrictionView(restrictions.save(r));}
}
