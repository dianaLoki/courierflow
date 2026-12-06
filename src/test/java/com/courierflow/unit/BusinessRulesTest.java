package com.courierflow.unit;
import com.courierflow.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import static com.courierflow.domain.OrderStatus.*;
import static org.junit.jupiter.api.Assertions.*;
/** Проверяет формулу, граничное время поиска и матрицу переходов. */
class BusinessRulesTest {
    private static BigDecimal b(String n){return new BigDecimal(n);}
    @Test void actualWeight(){assertEquals(b("455.00"),BusinessRules.price(b("3"),b("30"),b("20"),b("20"),b("250"),b("35"),b("100"),b("1")));}
    @Test void volumetricWeight(){assertEquals(b("1050.00"),BusinessRules.price(b("1"),b("50"),b("50"),b("20"),b("250"),b("35"),b("100"),b("1.5")));}
    @Test void rounding(){assertEquals(b("0.02"),BusinessRules.price(b("0.01"),b("1"),b("1"),b("1"),b("0"),b("1.5"),b("0"),b("1")));}
    @Test void schedule(){Instant now=Instant.parse("2026-12-06T10:00:00Z");assertTrue(BusinessRules.due(null,now));assertTrue(BusinessRules.due(now.plusSeconds(3600),now));assertFalse(BusinessRules.due(now.plusSeconds(3601),now));}
    @Test void distance(){assertEquals(0,BusinessRules.distance(55,37,55,37),1e-8);assertEquals(111.195,BusinessRules.distance(0,0,1,0),0.01);assertEquals(BusinessRules.distance(55,37,56,38),BusinessRules.distance(56,38,55,37),1e-8);}
    @ParameterizedTest @EnumSource(OrderStatus.class) void flags(OrderStatus s){assertEquals(Set.of(DELIVERED,CANCELLED,FAILED).contains(s),BusinessRules.terminal(s));assertEquals(Set.of(SCHEDULED,SEARCHING_COURIER,AWAITING_ACCEPTANCE).contains(s),BusinessRules.editable(s));assertEquals(Set.of(SCHEDULED,SEARCHING_COURIER,AWAITING_ACCEPTANCE,COURIER_ASSIGNED,PICKING_UP).contains(s),BusinessRules.cancellable(s));}
    @ParameterizedTest @EnumSource(OrderStatus.class) void everyTransition(OrderStatus from){Set<OrderStatus> allowed=switch(from){case COURIER_ASSIGNED->Set.of(PICKING_UP);case PICKING_UP->Set.of(PICKED_UP,FAILED);case PICKED_UP->Set.of(IN_TRANSIT,FAILED);case IN_TRANSIT->Set.of(DELIVERED,FAILED);default->Set.of();};for(var to:OrderStatus.values())assertEquals(allowed.contains(to),BusinessRules.courierTransition(from,to),from+" -> "+to);}
}
