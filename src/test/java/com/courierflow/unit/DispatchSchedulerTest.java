package com.courierflow.unit;

import com.courierflow.service.DispatchScheduler;
import com.courierflow.service.OrderService;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

/** Проверка передачи управления от планировщика транзакционному сервису. */
class DispatchSchedulerTest {
    /** Один вызов планировщика инициирует ровно один проход очереди. */
    @Test void delegatesQueueProcessing() {
        var orders=mock(OrderService.class);
        new DispatchScheduler(orders).run();
        verify(orders).tick();
        verifyNoMoreInteractions(orders);
    }
}
