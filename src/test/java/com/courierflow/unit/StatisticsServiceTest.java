package com.courierflow.unit;
import com.courierflow.service.*;
import com.courierflow.entity.DeliveryOrder;
import com.courierflow.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
/** Проверяет агрегацию и защиту CSV. */
class StatisticsServiceTest {
    @Test void deliveredOnly(){var orders=mock(OrderService.class);var done=new DeliveryOrder();done.setStatus(OrderStatus.DELIVERED);done.setCreatedAt(Instant.parse("2026-12-06T10:00:00Z"));done.setCompletedAt(done.getCreatedAt().plusSeconds(1200));done.setPrice(new BigDecimal("455.00"));done.setCourierId(2L);var cancelled=new DeliveryOrder();cancelled.setStatus(OrderStatus.CANCELLED);cancelled.setPrice(new BigDecimal("500.00"));cancelled.setCreatedAt(done.getCreatedAt());when(orders.statisticsOrders("a")).thenReturn(List.of(done,cancelled));var result=new StatisticsService(orders).summary("a");assertEquals(2,result.get("total"));assertEquals(1,result.get("delivered"));assertEquals(20L,result.get("averageMinutes"));assertEquals(new BigDecimal("455.00"),result.get("revenue"));}
    @Test void csvEscape(){assertEquals("\"'=1+1\"",StatisticsService.cell("=1+1"));assertEquals("\"a\"\"b\"",StatisticsService.cell("a\"b"));assertEquals("\"\"",StatisticsService.cell(""));}
}
