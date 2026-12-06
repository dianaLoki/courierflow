package com.courierflow.config;
import com.courierflow.dto.ApiModels.Registration;
import com.courierflow.domain.Role;
import com.courierflow.repository.UserAccountRepository;
import com.courierflow.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Locale;
/** Создает начального администратора, если учетная запись еще отсутствует. */
@Component
public class AdminInitializer implements CommandLineRunner {
    /** Репозиторий учетных записей или сервис пользователей. */
    private final UserAccountRepository users;
    /** Сервис учетных записей. */
    private final UserService service;
    /** Адрес начального администратора. */
    private final String email;
    /** Пароль начального администратора. */
    private final String password;
    /**
     * Создает компонент инициализации администратора.
     *
     * @param users репозиторий
     * @param service сервис
     * @param email адрес администратора
     * @param password пароль из окружения
     */
    public AdminInitializer(UserAccountRepository users,UserService service,@Value("${app.admin-email}") String email,@Value("${app.admin-password}") String password) {this.users=users;this.service=service;this.email=email;this.password=password;}
    /**
     * Создает начального администратора при отсутствии учетной записи.
     *
     * @param args аргументы запуска
     */
    @Override public void run(String... args) { if(users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).isEmpty()) service.create(new Registration(email,password,"Администратор","—"),Role.ADMIN); }
}
