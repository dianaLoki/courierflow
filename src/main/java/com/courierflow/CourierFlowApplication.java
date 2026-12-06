package com.courierflow;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
/** Точка входа веб-приложения CourierFlow. */
@SpringBootApplication
@EnableScheduling
public class CourierFlowApplication {
    /** Создает экземпляр компонента для использования Spring. */
    public CourierFlowApplication() {}
    /**
     * Запускает Spring Boot и встроенный HTTP-сервер.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) { SpringApplication.run(CourierFlowApplication.class, args); }
}
