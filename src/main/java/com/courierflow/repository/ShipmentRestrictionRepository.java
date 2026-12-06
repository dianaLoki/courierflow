package com.courierflow.repository;
import com.courierflow.entity.ShipmentRestriction;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности ShipmentRestriction. */
public interface ShipmentRestrictionRepository extends JpaRepository<ShipmentRestriction, Long> {
    /**
     * Поиск по заданному условию.
     * @return найденные записи
     */
    List<ShipmentRestriction> findByActiveTrueOrderByIdAsc();
}
