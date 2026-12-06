package com.courierflow.service;
import com.courierflow.dto.ApiModels.QuoteInput;
import com.courierflow.domain.BusinessRules;
import com.courierflow.entity.Tariff;
import com.courierflow.repository.*;
import com.courierflow.exception.ApiException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
/** Расчет цены по действующим тарифам. */
@Service
public class PricingService {
    /** Репозиторий тарифов. */
    private final TariffRepository tariffs;
    /** Репозиторий зон. */
    private final DeliveryZoneRepository zones;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param tariffs тарифы
     * @param zones зоны
     */
    public PricingService(TariffRepository tariffs,DeliveryZoneRepository zones){this.tariffs=tariffs;this.zones=zones;}
    /**
     * Возвращает тариф по идентификатору.
     *
     * @param id идентификатор
     * @return активный тариф
     */
    public Tariff tariff(Long id){return tariffs.findById(id).filter(Tariff::isActive).orElseThrow(()->ApiException.bad("Тариф недоступен"));}
    /**
     * Рассчитывает стоимость доставки по параметрам посылки.
     *
     * @param in параметры посылки
     * @return рассчитанная цена
     */
    public BigDecimal quote(QuoteInput in){var t=tariff(in.tariffId());var z=zones.findById(in.zoneId()).filter(x->x.isActive()).orElseThrow(()->ApiException.bad("Зона недоступна"));return BusinessRules.price(in.weight(),in.length(),in.width(),in.height(),t.getBasePrice(),t.getPricePerKg(),z.getSurcharge(),t.getUrgencyCoefficient());}
}
