package com.courierflow.unit;

import com.courierflow.service.AddressService;
import com.courierflow.service.PhotonClient;
import com.courierflow.exception.ApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Проверки адресного поиска без обращения к внешнему сервису. */
class AddressServiceTest {
    /** Условные ответы геокодера: Москва, область, Курск и улица без номера дома. */
    private static final String RESPONSE = """
      {"features":[
        {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Тверская улица","housenumber":"1"},"geometry":{"type":"Point","coordinates":[37.61,55.75]}},
        {"properties":{"countrycode":"RU","state":"Московская область","city":"Химки","street":"Тверская улица","housenumber":"1"},"geometry":{"type":"Point","coordinates":[37.45,55.9]}},
        {"properties":{"countrycode":"RU","state":"Курская область","city":"Курск","street":"Ленина","housenumber":"1"},"geometry":{"type":"Point","coordinates":[36.19,51.73]}},
        {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Арбат"},"geometry":{"type":"Point","coordinates":[37.59,55.75]}},
        {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Арбат","housenumber":"8"},"geometry":{"type":"Point","coordinates":[0,0]}},
        {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Тверская улица","housenumber":"1"},"geometry":{"type":"Point","coordinates":[37.61,55.75]}}
      ]}
      """;

    /** Пропускаются только уникальные адреса домов в Москве. */
    @Test void filtersOutsideMoscowAndIncompleteAddresses() throws Exception {
        var result=AddressService.parse(new ObjectMapper().readTree(RESPONSE));
        assertEquals(1,result.size());
        assertEquals("Москва, Тверская улица, 1",result.getFirst().address());
        assertEquals(55.75,result.getFirst().latitude());
        assertEquals(37.61,result.getFirst().longitude());
    }

    /** Непроверенные адреса отвергаются, повторный запрос обслуживается кэшем. */
    @Test void confirmedAddressAndCache() throws Exception {
        var client=mock(PhotonClient.class);
        when(client.search("Тверская 1")).thenReturn(new ObjectMapper().readTree(RESPONSE));
        var service=new AddressService(client,Clock.fixed(Instant.EPOCH,ZoneOffset.UTC));
        assertThrows(ApiException.class,()->service.require("Москва, Тверская улица, 1"));
        var a=service.search("Тверская 1").getFirst();
        assertEquals(a,service.require(a.address()));
        assertEquals(a,service.search("Тверская 1").getFirst());
        verify(client,times(1)).search("Тверская 1");
        assertThrows(ApiException.class,()->service.require("Курск, Ленина, 1"));
        assertThrows(ApiException.class,()->service.require("Москва, Тверская улица, 111111"));
        assertThrows(ApiException.class,()->service.search("а"));
    }

    /** По истечении срока подтверждения адрес необходимо выбрать повторно. */
    @Test void expiredConfirmation() throws Exception {
        var client=mock(PhotonClient.class);var clock=mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.EPOCH);
        when(client.search("Тверская 1")).thenReturn(new ObjectMapper().readTree(RESPONSE));
        var service=new AddressService(client,clock);
        var a=service.search("Тверская 1").getFirst();
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(3601));
        assertThrows(ApiException.class,()->service.require(a.address()));
        assertEquals(a,service.search("Тверская 1").getFirst());
    }
}
