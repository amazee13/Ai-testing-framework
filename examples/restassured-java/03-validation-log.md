# Stage 3 — Validation Log: Apply Promo Code to Cart

> Worked example. Abridged to the most instructive entries.

## Validation Log

| Stub | LLM suggestion | Source claimed | Observed behaviour | Verdict | Final assertion |
|------|----------------|---------------|--------------------|---------|-----------------|
| `applyPromo_validPercentCode_appliesDiscount` | `discountTotal == 5.0`, `grandTotal == 45.0` using `equalTo(5.0)` | Requirements | Body returns numbers as `5.00` (JSON number); RestAssured parses as `Float` by default, so `equalTo(5.0)` (Double) fails | ✏️ Corrected | Configure `JsonConfig` to parse as `BigDecimal`; compare with `comparesEqualTo(new BigDecimal("5.00"))` |
| `applyPromo_lowercaseCode_appliesDiscount` | `appliedPromo.code == "save10"` | Assumption | API returns canonical `"SAVE10"` | ✏️ Corrected | `appliedPromo.code == "SAVE10"` |
| `applyPromo_expiredCode_returns400` | `statusCode(400)`, `errorCode == PROMO_EXPIRED` | Contract | Service returns **422** `PROMO_EXPIRED` — consistent with `PROMO_NOT_ACTIVE`; the docs are wrong | ✏️ Corrected | `statusCode(422)`; stub renamed `applyPromo_expiredCode_returns422`. Docs ticket raised |
| `applyPromo_belowMinSpend_returns422` | `message contains "20.00"` | Requirements | Message is `"Spend £20.00 or more to use this code"` | ✅ Accepted | `message containsString("20.00")` — deliberately loose so copy changes don't break the test |
| `applyPromo_secondCode_returns409` | Assert 409 only | Contract | 409 returned; GET cart shows first code still applied | ✏️ Corrected | Added follow-up `GET` asserting `appliedPromo.code == first code` |
| `applyPromo_fixedDiscountExceedsSubtotal_capsGrandTotalAtZero` | `grandTotal == 0`, `discountTotal == 25.00` | Assumption | `discountTotal` is capped to **10.00**, not 25.00 | ✏️ Corrected | `discountTotal == 10.00`, `grandTotal == 0.00` |
| `applyPromo_percentOnOddSubtotal_roundsHalfUp` | Discount `4.99` | Assumption | Discount `5.00` (4.9995 rounds half-up) | ❌ Rejected | `discountTotal == 5.00`, `grandTotal == 28.33` |
| `applyPromo_otherBuyersCart_returns403` | Assert 403 | Contract | Returns **404** `CART_NOT_FOUND` — deliberate, to avoid revealing other carts exist | ✏️ Corrected | `statusCode(404)`; stub renamed `applyPromo_otherBuyersCart_returns404`. Confirmed intentional with dev lead; docs ticket raised |
| `applyPromo_promotionsServiceUnavailable_returns503` | Stop the Promotions Service container | Assumption | Shared staging — can't stop services | ✏️ Corrected | Use test-support fault-injection header `X-Test-Fault: promotions-timeout` (test env only) |
| `removeItem_subtotalFallsBelowMinSpend_autoRemovesPromo` | Check `promoRemovedReason == "MIN_SPEND_NOT_MET"` | Requirements | Matches | ✅ Accepted | As suggested |

## Documentation vs Reality Discrepancies

| Discrepancy | Documented | Observed | Decision | Ticket |
|-------------|------------|----------|----------|--------|
| Expired code status | 400 | 422 | Docs wrong — 422 is consistent with other business-rule errors | DOC-77 |
| Another buyer's cart | 403 | 404 | Intentional (avoid cart enumeration) — docs to be updated | DOC-78 |

## Completion Checklist

- [x] Every approved stub implemented
- [x] Every assertion checked against observed behaviour
- [x] No unverified assumptions remain
- [x] Discrepancies raised (DOC-77, DOC-78)
- [x] Test data created per test via `CartTestData`
- [x] Passes locally against staging
