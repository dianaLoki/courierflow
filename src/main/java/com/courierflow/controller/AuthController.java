package com.courierflow.controller;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.domain.Role;
import com.courierflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.security.Principal;
/** Регистрация, данные сессии и управление своим профилем. Вход и выход обрабатывает Spring Security. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    /** Репозиторий учетных записей или сервис пользователей. */
    private final UserService users;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param users сервис учетных записей
     */
    public AuthController(UserService users){this.users=users;}
    /**
     * Возвращает CSRF-токен и имена параметров для защищенных запросов.
     *
     * @param token токен сессии
     * @return токен для изменяющих запросов
     */
    @GetMapping("/csrf") public java.util.Map<String,String> csrf(CsrfToken token){return java.util.Map.of("headerName",token.getHeaderName(),"parameterName",token.getParameterName(),"token",token.getToken());}
    /**
     * Регистрирует клиента с ролью, заданной сервером.
     *
     * @param in данные клиента
     * @return новая учетная запись
     */
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public UserView register(@Valid @RequestBody Registration in){return users.create(in,Role.CLIENT);}
    /**
     * Возвращает профиль текущего пользователя.
     *
     * @param p текущая сессия
     * @return свой профиль
     */
    @GetMapping("/me") public UserView me(Principal p){return users.view(users.current(p.getName()));}
    /**
     * Обновляет данные существующей записи.
     *
     * @param p сессия
     * @param in данные
     * @return обновленный профиль
     */
    @PutMapping("/profile") public UserView edit(Principal p,@Valid @RequestBody ProfileInput in){return users.edit(p.getName(),in);}
    /**
     * Проверяет текущий пароль и сохраняет хеш нового пароля.
     *
     * @param p сессия
     * @param in пароли
     */
    @PutMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT) public void password(Principal p,@Valid @RequestBody PasswordInput in){users.password(p.getName(),in);}
}
