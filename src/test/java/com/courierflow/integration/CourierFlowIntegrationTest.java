package com.courierflow.integration;
import com.courierflow.domain.*;
import com.courierflow.dto.ApiModels.*;
import com.courierflow.repository.*;
import com.courierflow.service.*;
import com.courierflow.exception.ApiException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
/** Интеграционные тесты полного приложения на реальном PostgreSQL в отдельном контейнере. */
@SpringBootTest(properties={"app.scheduler-enabled=false","app.admin-email=admin@courierflow.local","app.admin-password=AdminLocal123!"})
@AutoConfigureMockMvc
@Testcontainers
class CourierFlowIntegrationTest {
    @Container @ServiceConnection static final PostgreSQLContainer<?> db=new PostgreSQLContainer<>("postgres:16-alpine");
    @Autowired UserService users; @Autowired OrderService orders; @Autowired DirectoryService dirs; @Autowired PricingService pricing;
    @Autowired CourierOfferRepository offers; @Autowired DeliveryOrderRepository orderRepo; @Autowired CourierProfileRepository courierRepo;
    @Autowired JdbcTemplate jdbc; @Autowired MockMvc mvc;
    @Autowired AddressService addresses;
    @org.springframework.test.context.bean.override.mockito.MockitoBean PhotonClient photon;
    /** Ответ внешнего геокодера в интеграционных тестах — фиксированные условные координаты. */
    private static final String ADDRESS_FIXTURE = """
        {"features":[
          {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Тверская","housenumber":"1"},"geometry":{"type":"Point","coordinates":[37.61,55.75]}},
          {"properties":{"countrycode":"RU","state":"Москва","city":"Москва","street":"Арбат","housenumber":"1"},"geometry":{"type":"Point","coordinates":[37.59,55.752]}},
          {"properties":{"countrycode":"RU","state":"Курская область","city":"Курск","street":"Ленина","housenumber":"1"},"geometry":{"type":"Point","coordinates":[36.19,51.73]}}
        ]}
        """;
    private static final String CLIENT="client@example.org", OTHER="other@example.org", COURIER="courier@example.org", SECOND="second@example.org", PASSWORD="Test12345!";
    @BeforeEach void reset() throws Exception {
        org.mockito.Mockito.when(photon.search(org.mockito.ArgumentMatchers.anyString())).thenReturn(json.readTree(ADDRESS_FIXTURE));
        addresses.search("Тверская 1"); addresses.search("Арбат 1");
        jdbc.execute("TRUNCATE order_status_history,courier_offers,delivery_orders,courier_profiles RESTART IDENTITY");jdbc.update("DELETE FROM users WHERE role <> 'ADMIN'");jdbc.update("DELETE FROM tariffs WHERE id > 2");jdbc.update("DELETE FROM delivery_zones WHERE id > 3");jdbc.update("DELETE FROM shipment_restrictions WHERE id > 3");jdbc.update("UPDATE tariffs SET base_price=250,price_per_kg=35,urgency_coefficient=CASE WHEN express THEN 1.5 ELSE 1 END,active=true");
        users.create(new Registration(CLIENT,PASSWORD,"Клиент","+79990000001"),Role.CLIENT);users.create(new Registration(OTHER,PASSWORD,"Другой клиент","+79990000002"),Role.CLIENT);users.create(new Registration(COURIER,PASSWORD,"Курьер","+79990000003"),Role.COURIER);}
    private BigDecimal b(String x){return new BigDecimal(x);}
    private OrderInput input(Instant requested){return new OrderInput(new QuoteInput(b("3"),b("30"),b("20"),b("20"),1L,2L),"Отправитель","+79990000001","Москва, Тверская, 1","Получатель","+79990000002","Москва, Арбат, 1",55.75,37.61,55.752,37.59,"Комментарий",requested);}
    private MockHttpSession login(String email) throws Exception {var result=mvc.perform(post("/api/auth/login").with(csrf()).param("username",email).param("password",email.startsWith("admin")?"AdminLocal123!":PASSWORD)).andExpect(status().isOk()).andReturn();return (MockHttpSession)result.getRequest().getSession(false);}
    @Test void fullLifecycleAndSecurity() throws Exception {
        var clientSession=login(CLIENT);mvc.perform(get("/api/auth/me").session(clientSession)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("CLIENT")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/api/admin/users").session(clientSession)).andExpect(status().isForbidden());
        mvc.perform(post("/api/client/orders").session(clientSession)).andExpect(status().isForbidden());
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
        orders.shift(COURIER,true);var created=orders.create(CLIENT,input(null));assertEquals(OrderStatus.AWAITING_ACCEPTANCE,created.status());assertEquals(b("455.00"),created.price());
        mvc.perform(get("/api/public/tracking/"+created.trackingNumber())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SEARCHING_COURIER")).andExpect(jsonPath("$.history.length()").value(1)).andExpect(jsonPath("$.trackingNumber").value(created.trackingNumber())).andExpect(jsonPath("$.senderPhone").doesNotExist()).andExpect(jsonPath("$.courierLatitude").doesNotExist());
        mvc.perform(get("/api/orders/"+created.id()).session(login(OTHER))).andExpect(status().isForbidden());
        var f=orders.offer(COURIER);assertNotNull(f);orders.respond(COURIER,f.id(),true);assertThrows(ApiException.class,()->orders.edit(CLIENT,created.id(),input(null)));assertThrows(ApiException.class,()->orders.changeStatus(COURIER,created.id(),OrderStatus.DELIVERED));
        for(var next:java.util.List.of(OrderStatus.PICKING_UP,OrderStatus.PICKED_UP,OrderStatus.IN_TRANSIT,OrderStatus.DELIVERED))orders.changeStatus(COURIER,created.id(),next);
        assertEquals(OrderStatus.DELIVERED,orders.detail(CLIENT,created.id()).status());assertEquals(CourierStatus.AVAILABLE,orders.myCourier(COURIER).status());assertEquals(6,orders.tracking(created.trackingNumber()).history().size());
        orders.shift(COURIER,false);assertEquals(CourierStatus.OFFLINE,orders.myCourier(COURIER).status());
    }
    @Test void declineAndQueue(){users.create(new Registration(SECOND,PASSWORD,"Второй","123"),Role.COURIER);orders.shift(COURIER,true);orders.shift(SECOND,true);var o=orders.create(CLIENT,input(null));var a=orders.offer(COURIER);var chosen=a!=null?COURIER:SECOND;var next=a!=null?SECOND:COURIER;orders.respond(chosen,orders.offer(chosen).id(),false);assertNotNull(orders.offer(next));assertEquals(o.id(),orders.offer(next).orderId());orders.respond(next,orders.offer(next).id(),true);orders.cancel(CLIENT,o.id());assertEquals(CourierStatus.AVAILABLE,orders.myCourier(next).status());}
    @Test void expiredAndScheduled(){orders.shift(COURIER,true);var future=orders.create(CLIENT,input(Instant.now().plusSeconds(7200)));assertEquals(OrderStatus.SCHEDULED,future.status());assertNull(orders.offer(COURIER));jdbc.update("UPDATE delivery_orders SET requested_delivery_at=now()+interval '30 minutes' WHERE id=?",future.id());orders.tick();var f=orders.offer(COURIER);assertNotNull(f);jdbc.update("UPDATE courier_offers SET expires_at=now()-interval '1 second' WHERE id=?",f.id());assertThrows(ApiException.class,()->orders.respond(COURIER,f.id(),true));orders.tick();assertEquals(OrderStatus.SEARCHING_COURIER,orders.detail(CLIENT,future.id()).status());assertEquals(CourierStatus.AVAILABLE,orders.myCourier(COURIER).status());assertEquals(OfferStatus.EXPIRED,offers.findById(f.id()).orElseThrow().getStatus());}
    @Test void pricingFixedAndEdit(){var o=orders.create(CLIENT,input(null));dirs.saveTariff(1L,new TariffInput("Обычная",b("300"),b("35"),b("1"),false,true));assertEquals(b("455.00"),orders.detail(CLIENT,o.id()).price());assertEquals(b("505.00"),orders.edit(CLIENT,o.id(),input(null)).price());assertEquals(OrderStatus.CANCELLED,orders.cancel(CLIENT,o.id()).status());}
    @Test void oneOfferUnderConcurrency() throws Exception {orders.shift(COURIER,true);try(var pool=Executors.newVirtualThreadPerTaskExecutor()){var a=pool.submit(()->orders.create(CLIENT,input(null)));var b=pool.submit(()->orders.create(OTHER,input(null)));a.get(20,TimeUnit.SECONDS);b.get(20,TimeUnit.SECONDS);}assertEquals(1,offers.findByStatus(OfferStatus.PENDING).size());assertEquals(1,orderRepo.findByStatus(OrderStatus.SEARCHING_COURIER).size());assertEquals(CourierStatus.RESERVED,orders.myCourier(COURIER).status());}
    @Test void adminAndValidation() throws Exception {var admin=login("admin@courierflow.local");mvc.perform(get("/api/admin/users").session(admin)).andExpect(status().isOk());mvc.perform(get("/api/admin/reports.csv").session(admin)).andExpect(status().isOk()).andExpect(header().string("Content-Disposition","attachment; filename=courierflow-orders.csv"));mvc.perform(post("/api/public/quote").with(csrf()).contentType("application/json").content("{}" )).andExpect(status().isBadRequest());mvc.perform(get("/api/public/tracking/NOT-FOUND")).andExpect(status().isNotFound());}
    /** Сериализация DTO тем же Jackson, который используется в приложении. */
    @Autowired com.fasterxml.jackson.databind.ObjectMapper json;

    /** Чтение идентификатора созданного объекта из HTTP-ответа. */
    private long responseId(org.springframework.test.web.servlet.ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsByteArray()).get("id").asLong();
    }

    /** Регистрация, редактирование профиля, смена пароля и прекращение сессии. */
    @Test void accountEndpoints() throws Exception {
        String email="new-client@example.org";
        var registration=new Registration(email,PASSWORD,"Новый клиент","+79990000005");
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType("application/json").content(json.writeValueAsString(registration)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("CLIENT")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType("application/json").content(json.writeValueAsString(registration)))
            .andExpect(status().isConflict());
        var session=login(email);
        mvc.perform(put("/api/auth/profile").session(session).with(csrf()).contentType("application/json").content(json.writeValueAsString(new ProfileInput("  Новое имя  ","+79990000006"))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.fullName").value("Новое имя"));
        mvc.perform(put("/api/auth/password").session(session).with(csrf()).contentType("application/json").content(json.writeValueAsString(new PasswordInput("Incorrect!","NewPass123!"))))
            .andExpect(status().isBadRequest());
        mvc.perform(put("/api/auth/password").session(session).with(csrf()).contentType("application/json").content(json.writeValueAsString(new PasswordInput(PASSWORD,"NewPass123!"))))
            .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/login").with(csrf()).param("username",email).param("password",PASSWORD)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).param("username",email).param("password","NewPass123!")).andExpect(status().isOk());
    }

    /** Управление сотрудниками и запрет отключения администратора или работающего курьера. */
    @Test void adminUserEndpoints() throws Exception {
        var admin=login("admin@courierflow.local");
        long id=responseId(mvc.perform(post("/api/admin/couriers").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new Registration(SECOND,PASSWORD,"Второй курьер","123")))).andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("COURIER")));
        mvc.perform(get("/api/admin/couriers").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        orders.shift(SECOND,true);
        mvc.perform(put("/api/admin/users/{id}/enabled",id).session(admin).with(csrf()).contentType("application/json").content("{\"enabled\":false}"))
            .andExpect(status().isConflict());
        orders.shift(SECOND,false);
        mvc.perform(put("/api/admin/users/{id}/enabled",id).session(admin).with(csrf()).contentType("application/json").content("{\"enabled\":false}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(false));
        mvc.perform(post("/api/auth/login").with(csrf()).param("username",SECOND).param("password",PASSWORD)).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/admin/users/{id}/enabled",id).session(admin).with(csrf()).contentType("application/json").content("{\"enabled\":true}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(true));
        mvc.perform(put("/api/admin/users/{id}/enabled",users.current("admin@courierflow.local").getId()).session(admin).with(csrf()).contentType("application/json").content("{\"enabled\":false}"))
            .andExpect(status().isBadRequest());
        mvc.perform(put("/api/admin/users/999999/enabled").session(admin).with(csrf()).contentType("application/json").content("{\"enabled\":false}"))
            .andExpect(status().isNotFound());
    }

    /** Создание, редактирование и деактивация справочников через REST. */
    @Test void directoryEndpoints() throws Exception {
        var admin=login("admin@courierflow.local");
        long tariff=responseId(mvc.perform(post("/api/admin/tariffs").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new TariffInput("Тестовый тариф",b("400"),b("20"),b("1"),false,true))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.basePrice").value(400)));
        long zone=responseId(mvc.perform(post("/api/admin/zones").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new ZoneInput("Тестовая зона","Описание",b("50"),true)))).andExpect(status().isOk()));
        long restriction=responseId(mvc.perform(post("/api/admin/restrictions").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new RestrictionInput("Тестовое ограничение","Описание",true)))).andExpect(status().isOk()));
        var quote=new QuoteInput(b("3"),b("30"),b("20"),b("20"),tariff,zone);
        mvc.perform(post("/api/public/quote").with(csrf()).contentType("application/json").content(json.writeValueAsString(quote)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(510));
        mvc.perform(put("/api/admin/tariffs/{id}",tariff).session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new TariffInput("Тестовый тариф",b("400"),b("20"),b("1"),false,false))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        mvc.perform(put("/api/admin/zones/{id}",zone).session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new ZoneInput("Тестовая зона","Обновлено",b("50"),false))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Обновлено"));
        mvc.perform(put("/api/admin/restrictions/{id}",restriction).session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(new RestrictionInput("Тестовое ограничение","Обновлено",false))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        for(String path:java.util.List.of("tariffs","zones","restrictions")) {
            mvc.perform(get("/api/admin/"+path).session(admin)).andExpect(status().isOk());
            mvc.perform(get("/api/public/"+path)).andExpect(status().isOk());
        }
        assertTrue(dirs.tariffs(false).stream().noneMatch(t->t.id().equals(tariff)));
        assertTrue(dirs.zones(false).stream().noneMatch(z->z.id().equals(zone)));
        assertTrue(dirs.restrictions(false).stream().noneMatch(r->r.id().equals(restriction)));
        mvc.perform(post("/api/public/quote").with(csrf()).contentType("application/json").content(json.writeValueAsString(quote))).andExpect(status().isBadRequest());
        assertThrows(ApiException.class,()->dirs.saveTariff(999999L,new TariffInput("Нет",b("1"),b("1"),b("1"),false,true)));
        assertThrows(ApiException.class,()->dirs.saveZone(999999L,new ZoneInput("Нет","Нет",b("1"),true)));
        assertThrows(ApiException.class,()->dirs.saveRestriction(999999L,new RestrictionInput("Нет","Нет",true)));
    }

    /** HTTP-сценарий клиента: создание, поиск, сортировка, редактирование, отмена. */
    @Test void clientOrderEndpoints() throws Exception {
        var client=login(CLIENT);
        String body=json.writeValueAsString(input(null));
        var created=mvc.perform(post("/api/client/orders").session(client).with(csrf()).contentType("application/json").content(body))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("SEARCHING_COURIER"));
        var node=json.readTree(created.andReturn().getResponse().getContentAsByteArray());long id=node.get("id").asLong();String tracking=node.get("trackingNumber").asText();
        orders.create(OTHER,input(null));
        for(String sort:java.util.List.of("oldest","newest","priceAsc","priceDesc"))
            mvc.perform(get("/api/orders").session(client).param("sort",sort).param("tracking",tracking.toLowerCase(java.util.Locale.ROOT)).param("size","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.items[0].trackingNumber").value(tracking));
        mvc.perform(get("/api/orders").session(client).param("page","1").param("size","1")).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(get("/api/orders").session(client).param("sort","invalid")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders").session(client).param("size","101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders").session(client).param("page","-1")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/client/orders/{id}",id).session(client).with(csrf()).contentType("application/json").content(body))
            .andExpect(status().isOk()).andExpect(jsonPath("$.trackingNumber").value(tracking));
        mvc.perform(post("/api/client/orders/{id}/cancel",id).session(login(OTHER)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/api/client/orders/{id}/cancel",id).session(client).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(post("/api/client/orders/{id}/cancel",id).session(client).with(csrf())).andExpect(status().isConflict());
    }

    /** Принятие предложения, передача геопозиции и завершение заказа через HTTP. */
    @Test void courierEndpoints() throws Exception {
        var courier=login(COURIER);var client=login(CLIENT);var admin=login("admin@courierflow.local");
        mvc.perform(get("/api/courier/me").session(courier)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OFFLINE"));
        String point=json.writeValueAsString(new LocationInput(55.75,37.61));
        mvc.perform(put("/api/courier/location").session(courier).with(csrf()).contentType("application/json").content(point)).andExpect(status().isConflict());
        mvc.perform(post("/api/courier/shift/start").session(courier).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AVAILABLE"));
        mvc.perform(post("/api/courier/shift/start").session(courier).with(csrf())).andExpect(status().isConflict());
        mvc.perform(put("/api/courier/location").session(courier).with(csrf()).contentType("application/json").content(point)).andExpect(status().isOk()).andExpect(jsonPath("$.latitude").value(55.75));
        var o=orders.create(CLIENT,input(null));var f=orders.offer(COURIER);assertNotNull(f);
        mvc.perform(get("/api/courier/offer").session(courier)).andExpect(status().isOk()).andExpect(jsonPath("$.offer.orderId").value(o.id()));
        mvc.perform(get("/api/courier/dashboard").session(courier)).andExpect(status().isOk())
            .andExpect(jsonPath("$.courier.status").value("RESERVED")).andExpect(jsonPath("$.offer.id").value(f.id())).andExpect(jsonPath("$.active").doesNotExist());
        mvc.perform(post("/api/courier/shift/end").session(courier).with(csrf())).andExpect(status().isConflict());
        mvc.perform(post("/api/courier/offers/{id}/accept",f.id()).session(courier).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(true));
        mvc.perform(get("/api/courier/dashboard").session(courier)).andExpect(status().isOk())
            .andExpect(jsonPath("$.active.id").value(o.id())).andExpect(jsonPath("$.offer").doesNotExist());
        mvc.perform(post("/api/courier/offers/{id}/accept",f.id()).session(courier).with(csrf())).andExpect(status().isConflict());
        mvc.perform(get("/api/orders/{id}",o.id()).session(client)).andExpect(status().isOk()).andExpect(jsonPath("$.courierLatitude").value(55.75));
        mvc.perform(get("/api/orders/{id}",o.id()).session(courier)).andExpect(status().isOk()).andExpect(jsonPath("$.courierLatitude").doesNotExist());
        for(var next:java.util.List.of(OrderStatus.PICKING_UP,OrderStatus.PICKED_UP,OrderStatus.IN_TRANSIT,OrderStatus.DELIVERED))
            mvc.perform(post("/api/courier/orders/{id}/status",o.id()).session(courier).with(csrf()).contentType("application/json").content(json.writeValueAsString(new StatusInput(next))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(next.name()));
        mvc.perform(get("/api/courier/statistics").session(courier)).andExpect(status().isOk()).andExpect(jsonPath("$.delivered").value(1));
        mvc.perform(get("/api/admin/statistics").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.revenue").value(455));
        mvc.perform(get("/api/orders/{id}",o.id()).session(client)).andExpect(status().isOk()).andExpect(jsonPath("$.courierLatitude").doesNotExist());
        mvc.perform(post("/api/courier/shift/end").session(courier).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OFFLINE"));
    }

    /** Отказ от предложения, запрет ответа чужого курьера и повторное распределение. */
    @Test void courierRejectEndpoint() throws Exception {
        users.create(new Registration(SECOND,PASSWORD,"Второй","123"),Role.COURIER);
        orders.shift(COURIER,true);var order=orders.create(CLIENT,input(null));var f=orders.offer(COURIER);assertNotNull(f);
        mvc.perform(post("/api/courier/offers/{id}/reject",f.id()).session(login(SECOND)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/api/courier/offers/{id}/reject",f.id()).session(login(COURIER)).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(false));
        assertNull(orders.offer(COURIER));orders.shift(SECOND,true);assertEquals(order.id(),orders.offer(SECOND).orderId());
    }

    /** Некорректный JSON, отсутствующий ресурс и ограничения ролей. */
    @Test void invalidRequestsAndRoleBoundaries() throws Exception {
        var client=login(CLIENT);var courier=login(COURIER);var admin=login("admin@courierflow.local");
        mvc.perform(post("/api/public/quote").with(csrf()).contentType("application/json").content("{" )).andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders/not-a-number").session(client)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/nonexistent").session(client)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/public/tariffs").with(csrf())).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/courier/me").session(client)).andExpect(status().isForbidden());
        mvc.perform(get("/api/courier/me").session(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/api/client/orders").session(courier).with(csrf()).contentType("application/json").content(json.writeValueAsString(input(null)))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/statistics").session(courier)).andExpect(status().isForbidden());
        mvc.perform(get("/api/orders/999999").session(client)).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders").session(client).param("tracking","' OR 1=1 --")).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }
    /** Редактирование отзывает предложение, отмена освобождает зарезервированного курьера. */
    @Test void pendingOfferWithdrawal() {
        orders.shift(COURIER,true);var order=orders.create(CLIENT,input(null));var first=orders.offer(COURIER);assertNotNull(first);
        var edited=orders.edit(CLIENT,order.id(),input(Instant.now().plusSeconds(7200)));
        assertEquals(OrderStatus.SCHEDULED,edited.status());assertNull(orders.offer(COURIER));
        assertEquals(OfferStatus.CANCELLED,offers.findById(first.id()).orElseThrow().getStatus());
        assertEquals(CourierStatus.AVAILABLE,orders.myCourier(COURIER).status());
        var immediate=orders.edit(CLIENT,order.id(),input(null));assertEquals(OrderStatus.AWAITING_ACCEPTANCE,immediate.status());
        var second=orders.offer(COURIER);assertNotNull(second);
        assertEquals(OrderStatus.CANCELLED,orders.cancel(CLIENT,order.id()).status());
        assertEquals(OfferStatus.CANCELLED,offers.findById(second.id()).orElseThrow().getStatus());
        assertEquals(CourierStatus.AVAILABLE,orders.myCourier(COURIER).status());
    }

    /** Ошибочные координаты и прошедшая дата не создают запись в БД. */
    @Test void invalidOrderDetails() {
        var original=input(null);
        var incomplete=new OrderInput(original.parcel(),original.senderName(),original.senderPhone(),original.senderAddress(),original.recipientName(),original.recipientPhone(),original.recipientAddress(),55.75,null,null,null,"",null);
        var notFinite=new OrderInput(original.parcel(),original.senderName(),original.senderPhone(),original.senderAddress(),original.recipientName(),original.recipientPhone(),original.recipientAddress(),Double.NaN,37.61,null,null,"",null);
        assertThrows(ApiException.class,()->orders.create(CLIENT,incomplete));
        assertThrows(ApiException.class,()->orders.create(CLIENT,notFinite));
        assertThrows(ApiException.class,()->orders.create(CLIENT,input(Instant.now().minusSeconds(60))));
        assertEquals(0,orderRepo.count());
    }

    /** Неудачная доставка завершает заказ, а клиент не может отменить полученную посылку. */
    @Test void failedDeliveryAndAccess() throws Exception {
        users.create(new Registration(SECOND,PASSWORD,"Второй","123"),Role.COURIER);
        orders.shift(COURIER,true);var o=orders.create(CLIENT,input(null));orders.respond(COURIER,orders.offer(COURIER).id(),true);
        assertThrows(ApiException.class,()->orders.changeStatus(SECOND,o.id(),OrderStatus.PICKING_UP));
        mvc.perform(get("/api/orders/{id}",o.id()).session(login(SECOND))).andExpect(status().isForbidden());
        orders.changeStatus(COURIER,o.id(),OrderStatus.PICKING_UP);orders.changeStatus(COURIER,o.id(),OrderStatus.PICKED_UP);
        assertThrows(ApiException.class,()->orders.cancel(CLIENT,o.id()));
        assertEquals(OrderStatus.FAILED,orders.changeStatus(COURIER,o.id(),OrderStatus.FAILED).status());
        assertEquals(CourierStatus.AVAILABLE,orders.myCourier(COURIER).status());
        assertThrows(ApiException.class,()->orders.changeStatus(COURIER,o.id(),OrderStatus.DELIVERED));
        var admin=login("admin@courierflow.local");
        mvc.perform(get("/api/orders").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/admin/reports.csv").session(admin)).andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string(org.hamcrest.Matchers.containsString(o.trackingNumber())));
    }
    /** Адреса проверяются сервером, подставленные клиентом координаты не сохраняются. */
    @Test void confirmedAddressEndpoints() throws Exception {
        var client=login(CLIENT);
        mvc.perform(get("/api/client/addresses").session(client).param("q","Тверская 1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].address").value("Москва, Тверская, 1"));
        mvc.perform(get("/api/client/addresses").session(login(COURIER)).param("q","Арбат"))
            .andExpect(status().isForbidden());
        var body=(com.fasterxml.jackson.databind.node.ObjectNode)json.valueToTree(input(null));
        body.put("senderAddress","Курск, Ленина, 1");
        mvc.perform(post("/api/client/orders").session(client).with(csrf()).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isBadRequest());
        body.put("senderAddress","Москва, Несуществующая, 999999");
        mvc.perform(post("/api/client/orders").session(client).with(csrf()).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isBadRequest());
        assertEquals(0,orderRepo.count());
        body.put("senderAddress","Москва, Тверская, 1");body.put("pickupLatitude",51.73);body.put("pickupLongitude",36.19);
        mvc.perform(post("/api/client/orders").session(client).with(csrf()).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.pickupLatitude").value(55.75))
            .andExpect(jsonPath("$.pickupLongitude").value(37.61));
    }
}
