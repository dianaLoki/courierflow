package com.courierflow.repository;
import com.courierflow.entity.CourierOffer;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности CourierOffer. */
public interface CourierOfferRepository extends JpaRepository<CourierOffer, Long> {
    /**
     * Поиск по заданному условию.
     * @param status значение условия поиска
     * @return найденные записи
     */
    List<CourierOffer> findByStatus(OfferStatus status);
    /**
     * Поиск по заданному условию.
     * @param orderId значение условия поиска
     * @return найденные записи
     */
    List<CourierOffer> findByOrderId(Long orderId);
    /**
     * Поиск по заданному условию.
     * @param orderId значение условия поиска
     * @param status значение условия поиска
     * @return найденные записи
     */
    Optional<CourierOffer> findByOrderIdAndStatus(Long orderId, OfferStatus status);
    /**
     * Поиск по заданному условию.
     * @param courierId значение условия поиска
     * @param status значение условия поиска
     * @return найденные записи
     */
    Optional<CourierOffer> findByCourierIdAndStatus(Long courierId, OfferStatus status);
}
