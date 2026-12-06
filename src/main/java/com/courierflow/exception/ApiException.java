package com.courierflow.exception;
import org.springframework.http.HttpStatus;
/** Ожидаемая ошибка бизнес-операции с HTTP-статусом. */
public class ApiException extends RuntimeException {
    /** HTTP-статус ошибки. */
    private final HttpStatus status;
    /**
     * Создает исключение с заданным HTTP-статусом и сообщением.
     *
     * @param status HTTP-статус
     * @param message безопасное сообщение
     */
    public ApiException(HttpStatus status,String message) { super(message); this.status=status; }
    /**
     * Возвращает HTTP-статус.
     *
     * @return HTTP-статус
     */
    public HttpStatus getStatus() { return status; }
    /**
     * Создает исключение некорректного запроса.
     *
     * @param message сообщение
     * @return ошибка запроса
     */
    public static ApiException bad(String message) { return new ApiException(HttpStatus.BAD_REQUEST,message); }
    /**
     * Создает исключение конфликта состояния.
     *
     * @param message сообщение
     * @return ошибка конфликта
     */
    public static ApiException conflict(String message) { return new ApiException(HttpStatus.CONFLICT,message); }
    /**
     * Создает исключение отсутствующего ресурса.
     *
     * @return ошибка отсутствия объекта
     */
    public static ApiException missing() { return new ApiException(HttpStatus.NOT_FOUND,"Объект не найден"); }
    /**
     * Создает исключение запрета доступа.
     *
     * @return ошибка доступа
     */
    public static ApiException forbidden() { return new ApiException(HttpStatus.FORBIDDEN,"Доступ запрещён"); }
}
