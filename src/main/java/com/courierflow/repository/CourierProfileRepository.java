package com.courierflow.repository;
import com.courierflow.entity.CourierProfile;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности CourierProfile. */
public interface CourierProfileRepository extends JpaRepository<CourierProfile, Long> {
    /**
     * Поиск по заданному условию.
     * @param userId значение условия поиска
     * @return найденные записи
     */
    Optional<CourierProfile> findByUserId(Long userId);
}
