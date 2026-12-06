package com.courierflow.repository;
import com.courierflow.entity.UserAccount;
import com.courierflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Репозиторий сущности UserAccount. */
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    /**
     * Поиск по заданному условию.
     * @param email значение условия поиска
     * @return найденные записи
     */
    Optional<UserAccount> findByEmail(String email);
}
