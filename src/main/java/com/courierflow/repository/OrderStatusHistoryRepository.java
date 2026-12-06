package com.courierflow.repository;
import com.courierflow.entity.OrderStatusHistory;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности OrderStatusHistory. */
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    /**
     * Поиск по заданному условию.
     * @param orderId значение условия поиска
     * @return найденные записи
     */
    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAscIdAsc(Long orderId);
}
