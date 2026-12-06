package com.courierflow.repository;
import com.courierflow.entity.DeliveryOrder;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности DeliveryOrder. */
public interface DeliveryOrderRepository extends JpaRepository<DeliveryOrder, Long> {
    /**
     * Поиск по заданному условию.
     * @param trackingNumber значение условия поиска
     * @return найденные записи
     */
    Optional<DeliveryOrder> findByTrackingNumber(String trackingNumber);
    /**
     * Поиск по заданному условию.
     * @param clientId значение условия поиска
     * @return найденные записи
     */
    List<DeliveryOrder> findByClientId(Long clientId);
    /**
     * Поиск по заданному условию.
     * @param courierId значение условия поиска
     * @return найденные записи
     */
    List<DeliveryOrder> findByCourierId(Long courierId);
    /**
     * Поиск по заданному условию.
     * @param status значение условия поиска
     * @return найденные записи
     */
    List<DeliveryOrder> findByStatus(OrderStatus status);
}
