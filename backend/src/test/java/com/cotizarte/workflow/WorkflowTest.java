package com.cotizarte.workflow;

import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.domain.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.context.annotation.*;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.support.TestPropertySourceUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class WorkflowTest {
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @EnableSpringDataWebSupport
    @ComponentScan({"com.cotizarte.backend.application", "com.cotizarte.backend.infrastructure.security",
            "com.cotizarte.backend.infrastructure.adapter.in.web"})
    static class Web {}

    // Single-process fixture for the web and application layers. No transaction or SQL simulation.
    static class Records {
        final Map<Long,Object> rows = new LinkedHashMap<>();
        final List<Object> details = new ArrayList<>();

        Object save(Object value) {
            var bean = new BeanWrapperImpl(value);
            Long id;
            if (value instanceof Customer c) id = c.getUser().getId();
            else if (value instanceof BakeryAdmin a) id = a.getUser().getId();
            else {
                id = (Long) bean.getPropertyValue("id");
                if (id == null) {
                    id = rows.size() + 1L;
                    bean.setPropertyValue("id", id);
                }
            }
            rows.put(id, value);
            return value;
        }

        Object repository(Class<?> port) {
            return Proxy.newProxyInstance(port.getClassLoader(), new Class<?>[]{port}, (proxy, method, args) -> {
                Object key = args == null ? null : args[0];
                Object row = rows.get(key);
                return switch (method.getName()) {
                    case "toString" -> port.getSimpleName();
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == key;
                    case "save" -> save(key);
                    case "saveAll" -> { details.addAll((List<?>) key); yield key; }
                    case "findById", "findByIdForUpdate" -> Optional.ofNullable(row);
                    case "existsById" -> row != null;
                    case "findByEmail", "existsByEmail" -> {
                        var match = rows.values().stream().map(User.class::cast)
                                .filter(u -> u.getEmail().equals(key)).findFirst();
                        yield method.getName().startsWith("exists") ? match.isPresent() : match;
                    }
                    case "findByIdAndBakeryId" -> Optional.ofNullable(row).filter(r ->
                            args[1].equals(new BeanWrapperImpl(r).getPropertyValue("bakeryId")));
                    case "existsByBakeryIdAndName", "existsByProductIdAndName" -> rows.values().stream()
                            .anyMatch(r -> args[1].equals(new BeanWrapperImpl(r).getPropertyValue("name")));
                    case "overlaps" -> false; // Only one slot in this fixture.
                    case "findByAvailabilitySlotId" -> rows.values().stream().map(Order.class::cast)
                            .filter(o -> key.equals(o.getAvailabilitySlotId())).findFirst();
                    case "findByCustomerId" -> new PageImpl<>(rows.values().stream().map(Order.class::cast)
                            .filter(o -> key.equals(o.getCustomerId())).toList());
                    case "findByOrderId" -> port == InvoiceRepositoryPort.class
                            ? rows.values().stream().map(Invoice.class::cast).filter(i -> key.equals(i.getOrderId())).findFirst()
                            : details;
                    case "findByRecipeId", "findByInvoiceId" -> details;
                    case "findActiveByProductId" -> rows.values().stream().map(ProductVariant.class::cast)
                            .filter(v -> v.isActive() && key.equals(v.getProductId())).toList();
                    default -> throw new UnsupportedOperationException(method.toString());
                };
            });
        }
    }

    private MockMvc mvc;
    private final JsonMapper json = new JsonMapper();

    private JsonNode call(String verb, String path, String jwt, Object body, int expected) throws Exception {
        var req = request(HttpMethod.valueOf(verb), "/api/" + path);
        if (jwt != null) req.header("Authorization", "Bearer " + jwt);
        if (body != null) req.contentType("application/json").content(json.writeValueAsBytes(body));
        var result = mvc.perform(req).andReturn();
        var response = result.getResponse();
        var data = json.readTree(response.getContentAsByteArray());
        assertEquals(expected, response.getStatus(), () -> path + " " + data.path("message") + " " + result.getResolvedException());
        return data.path("data");
    }

    private String register(String role, String email) throws Exception {
        var password = UUID.randomUUID().toString();
        call("POST", role, null, Map.of("firstName","Ana","surname","Demo","phone","3001234567",
                "email",email,"password",password),201);
        return call("POST","auth/login",null,Map.of("email",email,"password",password),200).path("token").asString();
    }

    @Test
    void purchaseWithSignedTokens() throws Exception {
        try (var ctx = new AnnotationConfigWebApplicationContext()) {
            ctx.setServletContext(new MockServletContext());
            TestPropertySourceUtils.addInlinedPropertiesToEnvironment(ctx,
                    "cotizarte.jwt.secret=" + UUID.randomUUID(), "cotizarte.jwt.expiration-minutes=120",
                    "cotizarte.jwt.issuer=cotizarte-backend", "cotizarte.cors.allowed-origins=http://localhost:5500,http://127.0.0.1:5500");
            ctx.register(Web.class);
            ctx.addBeanFactoryPostProcessor(factory -> {
                for (var port : List.of(UserRepositoryPort.class, CustomerRepositoryPort.class,
                        BakeryAdminRepositoryPort.class, BakeryRepositoryPort.class, AddressRepositoryPort.class,
                        CategoryRepositoryPort.class, SizeRepositoryPort.class, ProductRepositoryPort.class,
                        ProductVariantRepositoryPort.class, IngredientRepositoryPort.class, RecipeRepositoryPort.class,
                        RecipeDetailRepositoryPort.class, AvailabilitySlotRepositoryPort.class, OrderRepositoryPort.class,
                        OrderDetailRepositoryPort.class, InvoiceRepositoryPort.class, InvoiceDetailRepositoryPort.class)) {
                    factory.registerSingleton(port.getSimpleName(), new Records().repository(port));
                }
                factory.registerSingleton("reference", (RecipeReferencePort) (id, bakery) ->
                        factory.getBean(RecipeRepositoryPort.class).findById(id)
                                .filter(r -> r.isActive() && bakery.equals(r.getBakeryId())).isPresent());
            });
            ctx.refresh();
            mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(springSecurity()).build();
            for (String origin : java.util.List.of("http://localhost:5500", "http://127.0.0.1:5500")) {
                var preflight = mvc.perform(options("/api/orders").header("Origin", origin)
                        .header("Access-Control-Request-Method", "PATCH")
                        .header("Access-Control-Request-Headers", "Authorization")).andReturn().getResponse();
                assertEquals(origin, preflight.getHeader("Access-Control-Allow-Origin"));
            }
            call("GET","users/me",null,null,401);
            call("POST","customers",null,Map.of(),400);
            String admin = register("bakery-admins","admin@example.com");
            String client = register("customers","client@example.com");
            call("GET","users/me",client+"invalid",null,401);
            call("GET","customers/me",admin,null,403);
            call("GET","users",admin,null,403);
            call("POST","bakeries",admin,Map.of("name","Dulce","phone","3001234567"),201);
            String root = "bakeries/1/";
            call("GET",root+"ingredients",client,null,403);
            call("POST",root+"categories",admin,Map.of("name","Tortas"),201);
            call("POST",root+"categories",admin,Map.of("name","Tortas"),409);
            call("POST",root+"sizes",admin,Map.of("name","Mini","weight",90),201);
            call("POST",root+"ingredients",admin,Map.of("name","Harina","measurementUnit","GRAMS","stock",150),201);
            call("POST",root+"recipes",admin,Map.of("name","Base","wastePercentage",10,
                    "details",List.of(Map.of("ingredientId",1,"quantity",100))),201);
            call("POST",root+"products",admin,Map.of("categoryId",1,"name","Limón"),201);
            call("POST",root+"products/1/variants",admin,Map.of("sizeId",1,"recipeId",1,"name","Mini","price",8000,"units",1),201);
            assertEquals(1,call("GET","catalog/products/1",null,null,200).path("variants").size());
            var start = LocalDateTime.now().plusDays(1).withNano(0);
            call("POST",root+"availability-slots",admin,Map.of("status","AVAILABLE","startDatetime",start.toString(),
                    "endDatetime",start.plusHours(1).toString()),201);
            call("POST","customers/me/addresses",client,Map.of("rawAddress","Calle 1 # 2-3"),201);
            call("POST",root+"orders",client,Map.of("addressId",1,"availabilitySlotId",1,
                    "items",List.of(Map.of("productVariantId",1,"quantity",0))),400);
            for (int quantity : List.of(2,1)) {
                call("POST",root+"orders",client,Map.of("addressId",1,"availabilitySlotId",1,
                        "items",List.of(Map.of("productVariantId",1,"quantity",quantity))),quantity==2?409:201);
            }
            for (String state : List.of("IN_PROGRESS","READY","COMPLETED"))
                call("PATCH",root+"orders/1/status",admin,Map.of("status",state),200);
            assertEquals(50,call("GET",root+"ingredients/1",admin,null,200).path("stock").asInt());
            call("PATCH",root+"orders/1/invoice/pay",admin,null,200);
            var invoice = call("GET","orders/1/invoice",client,null,200);
            assertEquals("PAID",invoice.path("paymentStatus").asString());
            assertEquals(8000,invoice.path("totalAmount").asInt());
            assertEquals("COMPLETED",call("GET","orders",client,null,200).path("content").get(0).path("status").asString());
        }
    }
}
