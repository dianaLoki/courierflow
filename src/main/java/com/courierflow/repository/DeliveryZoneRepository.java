package com.courierflow.repository;
import com.courierflow.entity.DeliveryZone;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности DeliveryZone. */
public interface DeliveryZoneRepository extends JpaRepository<DeliveryZone, Long> {
    /**
     * Поиск по заданному условию.
     * @return найденные записи
     */
    List<DeliveryZone> findByActiveTrueOrderByIdAsc();
}
