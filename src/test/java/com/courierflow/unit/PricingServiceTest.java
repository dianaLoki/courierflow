package com.courierflow.unit;
import com.courierflow.dto.ApiModels.QuoteInput;
import com.courierflow.entity.*;
import com.courierflow.repository.*;
import com.courierflow.service.PricingService;
import com.courierflow.exception.ApiException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
/** Проверяет использование актуального справочника при расчете. */
class PricingServiceTest {
    private final TariffRepository tariffs=mock(TariffRepository.class);
    private final DeliveryZoneRepository zones=mock(DeliveryZoneRepository.class);
    private final PricingService service=new PricingService(tariffs,zones);
    private BigDecimal b(String v){return new BigDecimal(v);}
    private QuoteInput input(){return new QuoteInput(b("3"),b("30"),b("20"),b("20"),1L,2L);}
    private Tariff tariff(boolean active){var t=new Tariff();t.setActive(active);t.setBasePrice(b("250"));t.setPricePerKg(b("35"));t.setUrgencyCoefficient(b("1.5"));return t;}
    @Test void calculates(){when(tariffs.findById(1L)).thenReturn(Optional.of(tariff(true)));var z=new DeliveryZone();z.setActive(true);z.setSurcharge(b("100"));when(zones.findById(2L)).thenReturn(Optional.of(z));assertEquals(b("682.50"),service.quote(input()));}
    @Test void inactiveTariff(){when(tariffs.findById(1L)).thenReturn(Optional.of(tariff(false)));assertThrows(ApiException.class,()->service.quote(input()));verifyNoInteractions(zones);}
    @Test void absentZone(){when(tariffs.findById(1L)).thenReturn(Optional.of(tariff(true)));when(zones.findById(2L)).thenReturn(Optional.empty());assertThrows(ApiException.class,()->service.quote(input()));}
}
