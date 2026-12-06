package com.courierflow.security;
import com.courierflow.repository.UserAccountRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import java.util.Locale;
/** Аутентификация на основе HTTP-сессии, BCrypt, CSRF и правила доступа. */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    /** Создает экземпляр компонента для использования Spring. */
    public SecurityConfig() {}
    /**
     * Создает BCrypt-кодировщик паролей.
     *
     * @return кодировщик паролей
     */
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    /**
     * Создает сервис загрузки учетных записей для аутентификации.
     *
     * @param users репозиторий
     * @return сервис загрузки учетных записей
     */
    @Bean public UserDetailsService userDetailsService(UserAccountRepository users) {
        return email -> users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).map(u->User.withUsername(u.getEmail()).password(u.getPasswordHash()).roles(u.getRole().name()).disabled(!u.isEnabled()).build()).orElseThrow(()->new UsernameNotFoundException("Unknown account"));
    }
    /**
     * Настраивает права доступа, сессии, CSRF, вход и выход.
     *
     * @param http конфигурация безопасности
     * @return цепочка фильтров
     * @throws Exception при ошибке конфигурации
     */
    @Bean public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a->a
            .requestMatchers("/","/index.html","/css/**","/js/**","/favicon.ico","/error","/api/auth/csrf","/api/auth/register","/api/auth/login","/api/public/**","/swagger-ui.html","/swagger-ui/**","/v3/api-docs/**").permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .requestMatchers("/api/courier/**").hasRole("COURIER")
            .requestMatchers("/api/client/**").hasRole("CLIENT")
            .anyRequest().authenticated())
            .formLogin(f->f.loginProcessingUrl("/api/auth/login")
                .successHandler((req,res,auth)->{res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"ok\":true}");})
                .failureHandler((req,res,e)->{res.setStatus(401);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"message\":\"Неверный логин или пароль\"}");}))
            .logout(l->l.logoutUrl("/api/auth/logout").logoutSuccessHandler((req,res,a)->res.setStatus(204)).deleteCookies("JSESSIONID"))
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,x)->{res.setStatus(401);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"message\":\"Требуется вход\"}");})
                .accessDeniedHandler((req,res,x)->{res.setStatus(403);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"message\":\"Доступ запрещён или устарел CSRF-токен\"}");}));
        return http.build();
    }
}
