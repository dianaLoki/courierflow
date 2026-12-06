package com.courierflow.repository;
import com.courierflow.entity.Tariff;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности Tariff. */
public interface TariffRepository extends JpaRepository<Tariff, Long> {
    /**
     * Поиск по заданному условию.
     * @return найденные записи
     */
    List<Tariff> findByActiveTrueOrderByIdAsc();
}
