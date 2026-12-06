package com.courierflow.service;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.domain.*;
import com.courierflow.entity.*;
import com.courierflow.repository.*;
import com.courierflow.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** Управление учетными записями и профилями. */
@Service
public class UserService {
    /** Репозиторий учетных записей или сервис пользователей. */
    private final UserAccountRepository users;
    /** Доступ к профилям курьеров. */
    private final CourierProfileRepository couriers;
    /** Кодировщик паролей. */
    private final PasswordEncoder encoder;
    /** Блокировка изменения рабочего процесса. */
    private final WorkflowLock lock;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param users учетные записи
     * @param couriers профили
     * @param encoder хеширование
     * @param lock блокировка
     */
    public UserService(UserAccountRepository users,CourierProfileRepository couriers,PasswordEncoder encoder,WorkflowLock lock) { this.users=users;this.couriers=couriers;this.encoder=encoder;this.lock=lock; }
    /**
     * Загружает действующую учетную запись по адресу электронной почты.
     *
     * @param email имя сессии
     * @return действующая учетная запись
     */
    public UserAccount current(String email) { return users.findByEmail(email).filter(UserAccount::isEnabled).orElseThrow(ApiException::forbidden); }
    /**
     * Преобразует сущность в представление для API.
     *
     * @param u учетная запись
     * @return безопасное представление
     */
    public UserView view(UserAccount u) { return new UserView(u.getId(),u.getEmail(),u.getFullName(),u.getPhone(),u.getRole(),u.isEnabled()); }
    /**
     * Создает учетную запись, хеширует пароль и при необходимости создает профиль курьера.
     *
     * @param data данные
     * @param role роль, устанавливаемая сервером
     * @return созданная запись
     */
    @Transactional public UserView create(Registration data,Role role) {
        String email=data.email().trim().toLowerCase(Locale.ROOT);
        if(users.findByEmail(email).isPresent()) throw ApiException.conflict("Email уже используется");
        checkPassword(data.password());
        UserAccount u=new UserAccount();u.setEmail(email);u.setPasswordHash(encoder.encode(data.password()));u.setFullName(data.fullName().trim());u.setPhone(data.phone().trim());u.setRole(role);u.setEnabled(true);users.save(u);
        if(role==Role.COURIER) { CourierProfile c=new CourierProfile();c.setUserId(u.getId());c.setStatus(CourierStatus.OFFLINE);couriers.save(c); }
        return view(u);
    }
    /**
     * Обновляет данные существующей записи.
     *
     * @param email имя сессии
     * @param input новые данные
     * @return обновленный профиль
     */
    @Transactional public UserView edit(String email,ProfileInput input) { var u=current(email);u.setFullName(input.fullName().trim());u.setPhone(input.phone().trim());return view(users.save(u)); }
    /**
     * Проверяет текущий пароль и сохраняет хеш нового пароля.
     *
     * @param email имя сессии
     * @param input старый и новый пароль
     */
    @Transactional public void password(String email,PasswordInput input) {
        var u=current(email);if(!encoder.matches(input.oldPassword(),u.getPasswordHash())) throw ApiException.bad("Неверный текущий пароль");checkPassword(input.newPassword());u.setPasswordHash(encoder.encode(input.newPassword()));users.save(u);
    }
    /**
     * BCrypt ограничен 72 байтами.
     * @param password пароль
     */
    private void checkPassword(String password) { if(password.length()<8 || password.getBytes(StandardCharsets.UTF_8).length>72) throw ApiException.bad("Пароль: от 8 символов, не более 72 байт UTF-8"); }
    /**
     * Изменяет доступность учетной записи с проверкой ограничений.
     *
     * @param email имя администратора
     * @param id целевая запись
     * @param enabled новое состояние
     * @return запись
     */
    @Transactional public UserView enabled(String email,Long id,boolean enabled) {
        lock.acquire();var admin=current(email);var u=users.findById(id).orElseThrow(ApiException::missing);
        if(u.getId().equals(admin.getId()) || u.getRole()==Role.ADMIN) throw ApiException.bad("Нельзя отключить администратора");
        if(!enabled && u.getRole()==Role.COURIER) { var c=couriers.findByUserId(id).orElseThrow(ApiException::missing);if(c.getStatus()!=CourierStatus.OFFLINE) throw ApiException.conflict("Курьер должен завершить смену"); }
        u.setEnabled(enabled);return view(users.save(u));
    }
    /**
     * Возвращает список учетных записей без паролей.
     *
     * @return все учетные записи без паролей
     */
    public List<UserView> all() { return users.findAll().stream().map(this::view).toList(); }
}
