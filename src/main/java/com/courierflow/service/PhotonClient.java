package com.courierflow.service;

import com.courierflow.exception.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** HTTP-клиент сервиса геокодирования Photon на данных OpenStreetMap. */
@Component
public class PhotonClient {
    /** Адрес настроенного сервиса геокодирования. */
    private final String endpoint;
    /** Клиент с ограниченным временем соединения. */
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    /** Парсер ответов GeoJSON. */
    private final ObjectMapper json;

    /**
     * Создает клиент адресного поиска.
     * @param endpoint адрес API Photon, заданный конфигурацией сервера
     * @param json парсер JSON
     */
    public PhotonClient(@Value("${app.geocoder-url:https://photon.komoot.io/api/}") String endpoint, ObjectMapper json) {
        this.endpoint = endpoint;
        this.json = json;
    }

    /**
     * Выполняет ограниченный географически запрос адреса. Передается только текст адреса.
     * @param query поисковая строка
     * @return ответ GeoJSON
     * @throws ApiException если сервис недоступен
     */
    public JsonNode search(String query) {
        String params = "q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
            + "&limit=15&bbox=36.7,55.0,38.1,56.1";
        try {
            var request = HttpRequest.newBuilder(URI.create(endpoint + (endpoint.contains("?") ? "&" : "?") + params))
                .timeout(Duration.ofSeconds(8)).header("Accept", "application/json")
                .header("User-Agent", "CourierFlow/1.2 (educational address search)").GET().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) throw unavailable();
            var result = json.readTree(response.body());
            if (result == null || !result.path("features").isArray()) throw unavailable();
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable();
        } catch (IOException | IllegalArgumentException e) {
            throw unavailable();
        }
    }

    /**
     * Формирует безопасный ответ при ошибке внешнего сервиса.
     * @return ошибка HTTP 503
     */
    private ApiException unavailable() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
            "Сервис проверки адресов временно недоступен. Проверьте интернет и повторите поиск.");
    }
}
