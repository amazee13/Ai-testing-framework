package com.example.cart;

import io.restassured.http.ContentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Test data factory. Every test creates its own buyer, cart and promo through the
 * (test-environment-only) test-support API, so tests never share state.
 *
 * Stage 4 lesson: sharing seeded promo codes and buyers between tests was the
 * root cause of every flaky failure in this suite.
 */
final class CartTestData {

    static final ZoneId PROMO_ZONE = ZoneId.of("Europe/London");

    record Buyer(String id, String token) {}
    record Cart(String id, String itemId) {}
    record Promo(String code) {}

    private CartTestData() {}

    static Buyer newBuyer() {
        var body = given().contentType(ContentType.JSON)
                .body(Map.of("name", "qa-buyer-" + shortId()))
                .post("/test-support/buyers")
                .then().statusCode(201)
                .extract().jsonPath();
        return new Buyer(body.getString("id"), body.getString("token"));
    }

    /** Creates a cart containing a single item priced so the subtotal equals {@code subtotal}. */
    static Cart newCart(Buyer buyer, String subtotal) {
        var body = given().contentType(ContentType.JSON)
                .body(Map.of("buyerId", buyer.id(), "itemPrice", new BigDecimal(subtotal)))
                .post("/test-support/carts")
                .then().statusCode(201)
                .extract().jsonPath();
        return new Cart(body.getString("id"), body.getString("items[0].id"));
    }

    static PromoBuilder promo() {
        return new PromoBuilder();
    }

    static final class PromoBuilder {
        private final Map<String, Object> fields = new HashMap<>();

        private PromoBuilder() {
            fields.put("code", "QA" + shortId().toUpperCase());
            fields.put("type", "PERCENT");
            fields.put("value", new BigDecimal("10"));
            fields.put("timezone", PROMO_ZONE.getId());
            fields.put("startsAt", Instant.now().minus(1, ChronoUnit.DAYS).toString());
            fields.put("endsAt", Instant.now().plus(30, ChronoUnit.DAYS).toString());
        }

        PromoBuilder percent(String value) { fields.put("type", "PERCENT"); fields.put("value", new BigDecimal(value)); return this; }
        PromoBuilder fixed(String value)   { fields.put("type", "FIXED");   fields.put("value", new BigDecimal(value)); return this; }
        PromoBuilder minSpend(String value) { fields.put("minSpend", new BigDecimal(value)); return this; }
        PromoBuilder startsAt(Instant t)   { fields.put("startsAt", t.toString()); return this; }
        PromoBuilder endsAt(Instant t)     { fields.put("endsAt", t.toString()); return this; }
        PromoBuilder usage(int limit, int count) { fields.put("usageLimit", limit); fields.put("usageCount", count); return this; }
        PromoBuilder ruleType(String type) { fields.put("type", type); return this; }

        /** Ends at 23:59:59 today in the promo's own timezone — regression for BUG-1251. */
        PromoBuilder endsEndOfToday() {
            var endOfDay = LocalDate.now(PROMO_ZONE).atTime(23, 59, 59).atZone(PROMO_ZONE).toInstant();
            return endsAt(endOfDay);
        }

        Promo create() {
            given().contentType(ContentType.JSON)
                    .body(fields)
                    .post("/test-support/promos")
                    .then().statusCode(201);
            return new Promo((String) fields.get("code"));
        }
    }

    private static String shortId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
