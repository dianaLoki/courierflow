package com.courierflow.unit;
import com.courierflow.domain.*;
import com.courierflow.entity.*;
import com.courierflow.service.AssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
/** Проверяет выбор по расстоянию, нагрузке и времени ожидания. */
class AssignmentServiceTest {
    private final AssignmentService service=new AssignmentService();
    private final Instant now=Instant.parse("2026-12-06T10:00:00Z");
    private CourierProfile courier(long id,CourierStatus status,Double lat,Double lon){var c=new CourierProfile();ReflectionTestUtils.setField(c,"id",id);c.setStatus(status);c.setShiftStartedAt(now.minusSeconds(3600));c.setLatitude(lat);c.setLongitude(lon);c.setLocationUpdatedAt(now);return c;}
    private DeliveryOrder order(){var o=new DeliveryOrder();o.setPickupLatitude(55.75);o.setPickupLongitude(37.62);return o;}
    @Test void closestAvailable(){var far=courier(1,CourierStatus.AVAILABLE,55.90,37.62);var near=courier(2,CourierStatus.AVAILABLE,55.76,37.62);var busy=courier(3,CourierStatus.BUSY,55.75,37.62);assertEquals(near,service.choose(order(),List.of(far,near,busy),List.of(),now).orElseThrow());}
    @Test void missingLocationFallsBackToLoad(){var a=courier(1,CourierStatus.AVAILABLE,55.75,37.62);var b=courier(2,CourierStatus.AVAILABLE,null,null);var done=new DeliveryOrder();done.setCourierId(1L);done.setStatus(OrderStatus.DELIVERED);done.setCompletedAt(now.minusSeconds(30));assertEquals(b,service.choose(order(),List.of(a,b),List.of(done),now).orElseThrow());}
    @Test void staleLocationFallsBackToWaiting(){var a=courier(1,CourierStatus.AVAILABLE,55.75,37.62);a.setLocationUpdatedAt(now.minusSeconds(601));a.setLastAssignmentAt(now);var b=courier(2,CourierStatus.AVAILABLE,55.99,37.62);assertEquals(b,service.choose(order(),List.of(a,b),List.of(),now).orElseThrow());}
    @Test void tieBreakById(){var a=courier(3,CourierStatus.AVAILABLE,null,null);var b=courier(2,CourierStatus.AVAILABLE,null,null);assertEquals(b,service.choose(order(),List.of(a,b),List.of(),now).orElseThrow());}
    @Test void noCandidates(){assertTrue(service.choose(order(),List.of(courier(1,CourierStatus.RESERVED,null,null)),List.of(),now).isEmpty());}
    /** Доставки до начала смены, отмененные заказы и незавершенные записи не учитываются. */
    @Test void countsOnlyCompletedOrdersDuringShift(){
        var a=courier(1,CourierStatus.AVAILABLE,null,null);var b=courier(2,CourierStatus.AVAILABLE,null,null);
        var old=new DeliveryOrder();old.setCourierId(1L);old.setStatus(OrderStatus.DELIVERED);old.setCompletedAt(now.minusSeconds(7200));
        var cancelled=new DeliveryOrder();cancelled.setCourierId(1L);cancelled.setStatus(OrderStatus.CANCELLED);cancelled.setCompletedAt(now);
        var missing=new DeliveryOrder();missing.setCourierId(1L);missing.setStatus(OrderStatus.DELIVERED);
        assertEquals(a,service.choose(order(),List.of(a,b),List.of(old,cancelled,missing),now).orElseThrow());
    }
    /** Без координат отправления при равной нагрузке выбирается дольше ожидающий курьер. */
    @Test void missingPickupUsesWaitingTime(){
        var a=courier(1,CourierStatus.AVAILABLE,55.75,37.62);var b=courier(2,CourierStatus.AVAILABLE,55.99,37.62);
        a.setLastAssignmentAt(now);b.setLastAssignmentAt(now.minusSeconds(600));
        assertEquals(b,service.choose(new DeliveryOrder(),List.of(a,b),List.of(),now).orElseThrow());
    }
}
