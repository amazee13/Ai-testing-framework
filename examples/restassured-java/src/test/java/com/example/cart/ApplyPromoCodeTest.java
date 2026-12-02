package com.example.cart;

import com.example.cart.CartTestData.Buyer;
import com.example.cart.CartTestData.Cart;
import com.example.cart.CartTestData.Promo;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static com.example.cart.CartTestData.*;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * CART-412 — Apply promo code to cart.
 *
 * Final suite after Stage 3 (real-behaviour validation) and Stage 4 (integration hardening).
 * See 03-validation-log.md for why assertions differ from the original docs.
 */
@Tag("cart")
@Tag("regression")
@DisplayName("CART-412 Apply promo code")
class ApplyPromoCodeTest extends BaseApiTest {

    private Buyer buyer;

    @BeforeEach
    void freshBuyer() {
        buyer = newBuyer(); // Stage 4: fresh buyer per test — carts are one-per-buyer
    }

    // ---------- helpers ----------

    private ValidatableResponse apply(Buyer as, String cartId, Object code) {
        return given().spec(asBuyer(as))
                .body(Map.of("code", code))
                .post("/api/v1/carts/{cartId}/promo-code", cartId)
                .then();
    }

    private ValidatableResponse getCart(String cartId) {
        return given().spec(asBuyer(buyer)).get("/api/v1/carts/{cartId}", cartId).then();
    }

    private static BigDecimal money(String v) {
        return new BigDecimal(v);
    }

    private void assertCartUnchanged(Cart cart, String subtotal) {
        getCart(cart.id()).statusCode(200)
                .body("appliedPromo", nullValue())
                .body("discountTotal", comparesEqualTo(money("0.00")))
                .body("grandTotal", comparesEqualTo(money(subtotal)));
    }

    // ---------- tests ----------

    @Nested
    @DisplayName("Happy path")
    class HappyPath {

        @Test
        @Tag("smoke")
        void applyPromo_validPercentCode_appliesDiscount() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().percent("10").create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(200)
                    .body(matchesJsonSchemaInClasspath("schemas/cart-response-schema.json")) // Stage 4: Orders reads this shape
                    .body("subtotal", comparesEqualTo(money("50.00")))
                    .body("discountTotal", comparesEqualTo(money("5.00")))
                    .body("grandTotal", comparesEqualTo(money("45.00")))
                    .body("appliedPromo.code", equalTo(promo.code()))
                    .body("appliedPromo.type", equalTo("PERCENT"));
        }

        @Test
        void applyPromo_validFixedCode_appliesDiscount() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().fixed("7.50").create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(200)
                    .body("discountTotal", comparesEqualTo(money("7.50")))
                    .body("grandTotal", comparesEqualTo(money("42.50")))
                    .body("appliedPromo.type", equalTo("FIXED"));
        }

        @Test
        void applyPromo_lowercaseCode_appliesDiscount() {
            // BUG-1188 regression. Stage 3: API returns the code in canonical (upper) case.
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();

            apply(buyer, cart.id(), promo.code().toLowerCase())
                    .statusCode(200)
                    .body("appliedPromo.code", equalTo(promo.code()));
        }

        @Test
        void applyPromo_codeWithSurroundingWhitespace_appliesDiscount() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();

            apply(buyer, cart.id(), "  " + promo.code() + "  ")
                    .statusCode(200)
                    .body("appliedPromo.code", equalTo(promo.code()));
        }

        @Test
        @Tag("smoke")
        void removePromo_appliedCode_restoresTotals() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();
            apply(buyer, cart.id(), promo.code()).statusCode(200);

            given().spec(asBuyer(buyer))
                    .delete("/api/v1/carts/{cartId}/promo-code", cart.id())
                    .then()
                    .statusCode(200)
                    .body("appliedPromo", nullValue())
                    .body("discountTotal", comparesEqualTo(money("0.00")))
                    .body("grandTotal", comparesEqualTo(money("50.00")));
        }
    }

    @Nested
    @DisplayName("Negative and edge cases")
    class NegativeAndEdge {

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        void applyPromo_blankCode_returns400(String code) {
            Cart cart = newCart(buyer, "50.00");

            apply(buyer, cart.id(), code)
                    .statusCode(400)
                    .body("errorCode", equalTo("PROMO_CODE_REQUIRED"));
        }

        @Test
        void applyPromo_missingCodeField_returns400() {
            Cart cart = newCart(buyer, "50.00");

            given().spec(asBuyer(buyer))
                    .body(Map.of())
                    .post("/api/v1/carts/{cartId}/promo-code", cart.id())
                    .then()
                    .statusCode(400)
                    .body("errorCode", equalTo("PROMO_CODE_REQUIRED"));
        }

        @Test
        void applyPromo_unknownCode_returns404() {
            Cart cart = newCart(buyer, "50.00");

            apply(buyer, cart.id(), "DOESNOTEXIST999")
                    .statusCode(404)
                    .body("errorCode", equalTo("PROMO_NOT_FOUND"));
        }

        @Test
        void applyPromo_unknownCart_returns404() {
            Promo promo = promo().create();

            apply(buyer, "c_does_not_exist", promo.code())
                    .statusCode(404)
                    .body("errorCode", equalTo("CART_NOT_FOUND"));
        }

        @Test
        void applyPromo_secondCode_returns409() {
            Cart cart = newCart(buyer, "50.00");
            Promo first = promo().create();
            Promo second = promo().create();
            apply(buyer, cart.id(), first.code()).statusCode(200);

            apply(buyer, cart.id(), second.code())
                    .statusCode(409)
                    .body("errorCode", equalTo("PROMO_ALREADY_APPLIED"));

            // Stage 2 review: first code must still be applied
            getCart(cart.id()).body("appliedPromo.code", equalTo(first.code()));
        }

        @Test
        void applyPromo_belowMinSpend_returns422() {
            Cart cart = newCart(buyer, "19.99");
            Promo promo = promo().minSpend("20.00").create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(422)
                    .body("errorCode", equalTo("PROMO_MIN_SPEND_NOT_MET"))
                    // Stage 3: deliberately loose so copy changes don't break the test
                    .body("message", containsString("20.00"));
        }

        @Test
        void applyPromo_expiredCode_returns422() {
            // Stage 3: docs say 400, real service returns 422 (DOC-77)
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo()
                    .startsAt(Instant.now().minus(10, ChronoUnit.DAYS))
                    .endsAt(Instant.now().minus(1, ChronoUnit.DAYS))
                    .create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(422)
                    .body("errorCode", equalTo("PROMO_EXPIRED"));
        }

        @Test
        void applyPromo_notYetActiveCode_returns422() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo()
                    .startsAt(Instant.now().plus(1, ChronoUnit.DAYS))
                    .endsAt(Instant.now().plus(10, ChronoUnit.DAYS))
                    .create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(422)
                    .body("errorCode", equalTo("PROMO_NOT_ACTIVE"));
        }

        @Test
        void applyPromo_codeExpiringToday_isAcceptedUntilEndOfDayInPromoTimezone() {
            // BUG-1251 regression. Stage 4: end-of-day computed in the promo's zone, not the CI agent's.
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().endsEndOfToday().create();

            apply(buyer, cart.id(), promo.code()).statusCode(200);
        }

        @Test
        void applyPromo_usageLimitReached_returns422() {
            // Stage 4: fresh promo already at its limit — never a shared seeded code
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().usage(1, 1).create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(422)
                    .body("errorCode", equalTo("PROMO_USAGE_LIMIT_REACHED"));
        }

        @Test
        void applyPromo_fixedDiscountExceedsSubtotal_capsGrandTotalAtZero() {
            // BUG-1203 regression. Stage 3: discountTotal is capped too, not just grandTotal.
            Cart cart = newCart(buyer, "10.00");
            Promo promo = promo().fixed("25.00").create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(200)
                    .body("discountTotal", comparesEqualTo(money("10.00")))
                    .body("grandTotal", comparesEqualTo(money("0.00")));
        }

        @Test
        void applyPromo_percentOnOddSubtotal_roundsHalfUp() {
            // 15% of 33.33 = 4.9995 -> 5.00 half-up. Stage 3: LLM suggested 4.99 — rejected.
            Cart cart = newCart(buyer, "33.33");
            Promo promo = promo().percent("15").create();

            apply(buyer, cart.id(), promo.code())
                    .statusCode(200)
                    .body("discountTotal", comparesEqualTo(money("5.00")))
                    .body("grandTotal", comparesEqualTo(money("28.33")));
        }

        @Test
        void removeItem_subtotalFallsBelowMinSpend_autoRemovesPromo() {
            // AC9 / BUG-1290 regression
            Cart cart = newCart(buyer, "25.00");
            Promo promo = promo().minSpend("20.00").create();
            apply(buyer, cart.id(), promo.code()).statusCode(200);

            given().spec(asBuyer(buyer))
                    .delete("/api/v1/carts/{cartId}/items/{itemId}", cart.id(), cart.itemId())
                    .then()
                    .statusCode(200)
                    .body("appliedPromo", nullValue())
                    .body("promoRemovedReason", equalTo("MIN_SPEND_NOT_MET"))
                    .body("discountTotal", comparesEqualTo(money("0.00")));
        }

        @Test
        void applyPromo_noToken_returns401() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();

            given().contentType("application/json")
                    .body(Map.of("code", promo.code()))
                    .post("/api/v1/carts/{cartId}/promo-code", cart.id())
                    .then()
                    .statusCode(401)
                    .body("errorCode", equalTo("UNAUTHORISED"));
        }

        @Test
        void applyPromo_otherBuyersCart_returns404() {
            // Stage 3: docs say 403; service returns 404 to avoid revealing other carts exist (DOC-78)
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();
            Buyer otherBuyer = newBuyer();

            apply(otherBuyer, cart.id(), promo.code())
                    .statusCode(404)
                    .body("errorCode", equalTo("CART_NOT_FOUND"));

            assertCartUnchanged(cart, "50.00");
        }
    }

    @Nested
    @DisplayName("Integration scenarios")
    class Integration {

        // Stage 3: shared staging can't stop services, so faults are injected with a
        // test-environment-only header.

        @Test
        void applyPromo_promotionsServiceUnavailable_returns503() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().create();

            given().spec(asBuyer(buyer))
                    .header("X-Test-Fault", "promotions-timeout")
                    .body(Map.of("code", promo.code()))
                    .post("/api/v1/carts/{cartId}/promo-code", cart.id())
                    .then()
                    .statusCode(503)
                    .body("errorCode", equalTo("PROMOTIONS_UNAVAILABLE"));

            assertCartUnchanged(cart, "50.00");
        }

        @Test
        void applyPromo_promotionsServiceSlow_stillAppliesDiscount() {
            // Added in Stage 4 from integration reasoning
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().percent("10").create();

            given().spec(asBuyer(buyer))
                    .header("X-Test-Fault", "promotions-delay-2s")
                    .body(Map.of("code", promo.code()))
                    .post("/api/v1/carts/{cartId}/promo-code", cart.id())
                    .then()
                    .statusCode(200)
                    .body("grandTotal", comparesEqualTo(money("45.00")));
        }

        @Test
        void applyPromo_unknownPromoRuleType_returnsHandledError() {
            Cart cart = newCart(buyer, "50.00");
            Promo promo = promo().ruleType("BUY_X_GET_Y").create(); // not supported by Cart API yet

            apply(buyer, cart.id(), promo.code())
                    .statusCode(both(greaterThanOrEqualTo(400)).and(lessThan(500)))
                    .body("errorCode", notNullValue());

            assertCartUnchanged(cart, "50.00");
        }
    }
}
