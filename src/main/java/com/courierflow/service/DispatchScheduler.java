package com.courierflow.service;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
/** Периодическая обработка очереди заказов и истечения предложений. */
@Component
@ConditionalOnProperty(name="app.scheduler-enabled",havingValue="true",matchIfMissing=true)
public class DispatchScheduler {
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /**
     * Создает планировщик обработки очереди.
     *
     * @param orders сервис заказов
     */
    public DispatchScheduler(OrderService orders){this.orders=orders;}
    /** Обрабатывает очередь каждые десять секунд. */
    @Scheduled(fixedDelay=10000,initialDelay=10000) public void run(){orders.tick();}
}
