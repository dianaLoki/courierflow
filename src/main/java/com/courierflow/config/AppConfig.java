package com.courierflow.config;
import org.springframework.context.annotation.*;
import java.time.Clock;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
/** Общая конфигурация приложения. */
@Configuration
public class AppConfig {
    /** Создает экземпляр компонента для использования Spring. */
    public AppConfig() {}
    /**
     * Создает часы приложения в UTC.
     *
     * @return часы UTC для бизнес-правил
     */
    @Bean public Clock clock() { return Clock.systemUTC(); }
    /**
     * Создает описание REST API для Swagger.
     *
     * @return описание REST API
     */
    @Bean public OpenAPI openAPI() { return new OpenAPI().info(new Info().title("CourierFlow API").version("1.2").description("Служба курьерской доставки. Для записи требуется сессия и CSRF-токен из /api/auth/csrf.")); }
}
