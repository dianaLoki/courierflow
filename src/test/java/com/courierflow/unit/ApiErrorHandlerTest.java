package com.courierflow.unit;

import com.courierflow.exception.ApiErrorHandler;
import com.courierflow.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;

/** Проверяет HTTP-статусы и отсутствие внутренних деталей в публичных ответах. */
class ApiErrorHandlerTest {
    private final ApiErrorHandler handler=new ApiErrorHandler();

    /** Конфликт целостности не раскрывает текст SQL или ограничения БД. */
    @Test void integrityIsSanitized() {
        var response=handler.integrity(new DataIntegrityViolationException("internal SQL detail"));
        assertEquals(409,response.getStatusCode().value());
        assertFalse(response.getBody().get("message").contains("internal SQL detail"));
    }

    /** Неизвестные ошибки возвращают безопасное сообщение HTTP 500. */
    @Test void unexpectedIsSanitized() {
        var response=handler.unexpected(new IllegalStateException("private detail"));
        assertEquals(500,response.getStatusCode().value());
        assertFalse(response.getBody().get("message").contains("private detail"));
    }

    /** Запрет доступа и ожидаемая ошибка сохраняют корректный HTTP-статус. */
    @Test void expectedStatuses() {
        assertEquals(403,handler.denied(new SecurityException()).getStatusCode().value());
        assertEquals(409,handler.domain(ApiException.conflict("Конфликт")).getStatusCode().value());
        assertEquals(400,handler.invalid(new IllegalArgumentException()).getStatusCode().value());
    }
}
