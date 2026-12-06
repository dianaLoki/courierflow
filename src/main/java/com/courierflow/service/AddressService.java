package com.courierflow.service;

import com.courierflow.exception.ApiException;
import com.courierflow.dto.ApiModels.AddressView;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.Instant;
import java.util.*;

/** Поиск домов Москвы и серверное подтверждение адресов по результатам геокодирования. */
@Service
public class AddressService {
    /** Источник адресных данных. */
    private final PhotonClient photon;
    /** Часы для срока действия результатов. */
    private final Clock clock;
    /** Ограниченный кэш подтвержденных адресов; клиент не может добавлять записи напрямую. */
    private final Map<String, CachedAddress> verified = new LinkedHashMap<>();
    /** Кэш повторяющихся поисковых запросов. */
    private final Map<String, CachedSearch> queries = new LinkedHashMap<>();
    /**
     * Сохраняет подтвержденный адрес и срок его действия.
     * @param value адрес
     * @param expiresAt срок действия
     */
    private record CachedAddress(AddressView value, Instant expiresAt) {}
    /**
     * Сохраняет результаты поиска и время их истечения.
     * @param values адреса
     * @param expiresAt срок действия
     */
    private record CachedSearch(List<AddressView> values, Instant expiresAt) {}

    /**
     * Создает сервис адресного поиска.
     * @param photon клиент геокодирования
     * @param clock часы приложения
     */
    public AddressService(PhotonClient photon, Clock clock) { this.photon = photon; this.clock = clock; }

    /**
     * Ищет адреса домов в Москве, исключая результаты за пределами города.
     * @param query строка поиска
     * @return до восьми подтверждаемых адресов с координатами
     * @throws ApiException при ошибке поиска или недопустимой длине запроса
     */
    public synchronized List<AddressView> search(String query) {
        String q = query == null ? "" : query.strip();
        if (q.length() < 3 || q.length() > 200) throw ApiException.bad("Введите от 3 до 200 символов адреса");
        String key = q.toLowerCase(Locale.ROOT);
        Instant now = clock.instant();
        var cached = queries.get(key);
        if (cached != null && cached.expiresAt().isAfter(now)) return cached.values();
        var results = parse(photon.search(q));
        Instant expiry = clock.instant().plusSeconds(3600);
        for (var address : results) {
            verified.put(address.address(), new CachedAddress(address, expiry));
        }
        queries.put(key, new CachedSearch(results, clock.instant().plusSeconds(60)));
        verified.entrySet().removeIf(e -> !e.getValue().expiresAt().isAfter(now));
        queries.entrySet().removeIf(e -> !e.getValue().expiresAt().isAfter(now));
        while (verified.size() > 2048) verified.remove(verified.keySet().iterator().next());
        while (queries.size() > 128) queries.remove(queries.keySet().iterator().next());
        return results;
    }

    /**
     * Возвращает адрес, ранее полученный сервером из геокодера, а не от браузера.
     * @param address точное название выбранного адреса
     * @return подтвержденный адрес с доверенными координатами
     * @throws ApiException если адрес не выбран или срок подтверждения истек
     */
    public synchronized AddressView require(String address) {
        var cached = address == null ? null : verified.get(address.strip());
        if (cached == null || !cached.expiresAt().isAfter(clock.instant()))
            throw ApiException.bad("Выберите существующий адрес в Москве из подсказок (при необходимости выполните поиск повторно)");
        return cached.value();
    }

    /**
     * Преобразует ответ геокодера в список адресов домов Москвы.
     * Проверяются регион, страна, улица, номер дома и конечность координат.
     * @param response ответ GeoJSON
     * @return уникальные адреса
     */
    public static List<AddressView> parse(JsonNode response) {
        Map<String, AddressView> result = new LinkedHashMap<>();
        for (var feature : response.path("features")) {
            var p = feature.path("properties");
            String country = p.path("countrycode").asText("");
            String state = p.path("state").asText("");
            String city = p.path("city").asText("");
            String street = p.path("street").asText("").strip();
            String house = p.path("housenumber").asText("").strip();
            if (!country.equalsIgnoreCase("RU") || !(state.isBlank() ? isMoscow(city) : isMoscow(state))
                || street.isBlank() || house.isBlank()) continue;
            var coordinates = feature.path("geometry").path("coordinates");
            if (!feature.path("geometry").path("type").asText().equals("Point") || !coordinates.isArray()
                || coordinates.size() < 2 || !coordinates.get(0).isNumber() || !coordinates.get(1).isNumber()) continue;
            double lon = coordinates.get(0).asDouble(), lat = coordinates.get(1).asDouble();
            if (!Double.isFinite(lat) || !Double.isFinite(lon) || lat < 55.0 || lat > 56.1 || lon < 36.7 || lon > 38.1) continue;
            String locality = city.isBlank() || isMoscow(city) ? "" : city + ", ";
            String district = p.path("district").asText("");
            String address = "Москва, " + locality + street + ", " + house;
            // Учитываем район для одноименных улиц внутри города, если геокодер его передает.
            if (!district.isBlank() && !isMoscow(district) && !district.equalsIgnoreCase(city)) address += " (" + district + ")";
            if (address.length() <= 300) result.putIfAbsent(address, new AddressView(address, lat, lon));
            if (result.size() == 8) break;
        }
        return List.copyOf(result.values());
    }

    /**
     * Проверяет точное название федерального города, исключая Московскую область.
     * @param value название региона или города
     * @return соответствует ли название Москве
     */
    private static boolean isMoscow(String value) {
        return Set.of("москва", "город москва", "г. москва", "moscow", "moskva", "moscow city", "moscow federal city")
            .contains(value.strip().toLowerCase(Locale.ROOT));
    }
}
