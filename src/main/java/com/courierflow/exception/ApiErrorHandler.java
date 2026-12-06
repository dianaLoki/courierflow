package com.courierflow.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.*;
import java.util.Map;
/** Единый формат ошибок REST API без внутренних трассировок. */
@RestControllerAdvice
public class ApiErrorHandler {
    /** Создает экземпляр компонента для использования Spring. */
    public ApiErrorHandler() {}
    /** Журнал диагностических сообщений. */
    private static final Logger log=LoggerFactory.getLogger(ApiErrorHandler.class);
    /**
     * Преобразует исключение бизнес-логики в HTTP-ответ.
     *
     * @param e ошибка бизнес-правила
     * @return HTTP-ответ
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String,String>> domain(ApiException e) { return ResponseEntity.status(e.getStatus()).body(Map.of("message",e.getMessage())); }
    /**
     * Возвращает сообщение о нарушении ограничений входных данных.
     *
     * @param e ошибка валидации
     * @return HTTP 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> validation(MethodArgumentNotValidException e) {
        var field=e.getBindingResult().getFieldError();
        return ResponseEntity.badRequest().body(Map.of("message",field==null?"Проверьте данные": "Некорректное поле: "+field.getField()+" — "+field.getDefaultMessage()));
    }
    /**
     * Обрабатывает некорректный формат запроса.
     *
     * @param e ошибка формата
     * @return HTTP 400
     */
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,IllegalArgumentException.class})
    public ResponseEntity<Map<String,String>> invalid(Exception e) { return ResponseEntity.badRequest().body(Map.of("message","Некорректный формат данных")); }
    /**
     * Обрабатывает нарушение ограничения целостности данных.
     *
     * @param e нарушение ограничения БД
     * @return HTTP 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,String>> integrity(DataIntegrityViolationException e) { return ResponseEntity.status(409).body(Map.of("message","Операция нарушает ограничения данных")); }
    /**
     * Возвращает ответ о запрете доступа.
     *
     * @param e ошибка прав доступа
     * @return HTTP 403
     */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<Map<String,String>> denied(Exception e) { return ResponseEntity.status(403).body(Map.of("message","Доступ запрещён")); }
    /**
     * Возвращает ответ об отсутствии ресурса.
     *
     * @param e отсутствующий ресурс
     * @return HTTP 404
     */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Map<String,String>> notFound(Exception e) { return ResponseEntity.status(404).body(Map.of("message","Ресурс не найден")); }
    /**
     * Обрабатывает неподдерживаемый HTTP-метод.
     *
     * @param e недопустимый HTTP-метод
     * @return HTTP 405
     */
    @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String,String>> method(Exception e) { return ResponseEntity.status(405).body(Map.of("message","HTTP-метод не поддерживается")); }
    /**
     * Записывает неожиданную ошибку в журнал и возвращает безопасный ответ.
     *
     * @param e неизвестная ошибка
     * @return безопасный ответ HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,String>> unexpected(Exception e) { log.error("Unexpected request failure",e); return ResponseEntity.internalServerError().body(Map.of("message","Не удалось выполнить операцию")); }
}
