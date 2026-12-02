# Stage 1 — Context: Apply Promo Code to Cart

> Worked example. Feature, API and systems are fictional.

---

## Feature

**Name:** CART-412 — Apply promo code to cart  
**Type:** [x] New feature  [ ] Change to existing feature  [ ] Bug fix  [ ] Integration  

**One-line description:** A buyer can enter a promo code at checkout, and if it's valid the discount is applied to their cart total.

---

## Requirements

**User story:** As a buyer, I want to apply a promo code to my cart so that I get the advertised discount before I pay.

**Acceptance criteria:**

- AC1: Given a valid, active promo code, when the buyer applies it, the cart's `discountTotal` reflects the promotion and `grandTotal` is reduced accordingly.
- AC2: Promo codes are case-insensitive and surrounding whitespace is ignored.
- AC3: Only one promo code can be applied to a cart at a time. Applying a second code returns an error; the first code stays applied.
- AC4: If the cart subtotal is below the promotion's minimum spend, the code is rejected with a message stating the minimum spend.
- AC5: Expired codes and codes not yet active are rejected.
- AC6: A code that has reached its global usage limit is rejected.
- AC7: The discount can never make `grandTotal` negative; it is capped at the cart subtotal.
- AC8: The buyer can remove an applied code, restoring the original totals.
- AC9: If items are removed so the subtotal falls below minimum spend, the promo is automatically removed and the response includes a `promoRemovedReason`.

---

## API / Interface Contract

**Apply:** `POST /api/v1/carts/{cartId}/promo-code`

Request:
```json
{ "code": "SAVE10" }
```

Response `200 OK`:
```json
{
  "cartId": "c_123",
  "subtotal": 50.00,
  "discountTotal": 5.00,
  "grandTotal": 45.00,
  "appliedPromo": { "code": "SAVE10", "type": "PERCENT", "value": 10 },
  "promoRemovedReason": null
}
```

**Remove:** `DELETE /api/v1/carts/{cartId}/promo-code` → `200 OK` with cart body, `appliedPromo: null`

**Auth:** Bearer token. Buyer can only modify their own cart.

**Documented error states:**

| Status | `errorCode` | When |
|--------|-------------|------|
| 400 | `PROMO_CODE_REQUIRED` | `code` missing or blank |
| 400 | `PROMO_EXPIRED` | Code past its end date |
| 401 | `UNAUTHORISED` | Missing/invalid token |
| 403 | `FORBIDDEN` | Cart belongs to another buyer |
| 404 | `CART_NOT_FOUND` | Unknown cart |
| 404 | `PROMO_NOT_FOUND` | Unknown code |
| 409 | `PROMO_ALREADY_APPLIED` | Cart already has a code |
| 422 | `PROMO_MIN_SPEND_NOT_MET` | Subtotal below minimum |
| 422 | `PROMO_NOT_ACTIVE` | Start date in future |
| 422 | `PROMO_USAGE_LIMIT_REACHED` | Global limit hit |
| 503 | `PROMOTIONS_UNAVAILABLE` | Promotions service down/timeout |

---

## Integration Points

| System | Type of interaction | Potential failure mode |
|--------|-------------------|----------------------|
| Promotions Service | Cart API calls it to validate a code and fetch its rules | Timeout, 5xx, returns rule type Cart API doesn't recognise |
| Pricing Service | Cart API calls it to recalculate totals after discount | Rounding differences, stale prices |
| Orders Service | Reads `appliedPromo` from the cart at checkout | Schema mismatch if `appliedPromo` shape changes |
| Promotions DB (usage counter) | Promotions Service increments usage on order placement, not on apply | Race condition near usage limit |

---

## Known Edge Cases and Past Bugs

- **BUG-1188:** Lowercase codes were rejected as `PROMO_NOT_FOUND` (fixed; needs regression test)
- **BUG-1203:** Fixed-amount discount larger than subtotal produced a negative `grandTotal`
- **BUG-1251:** Promo expiring "today" was rejected from 00:00 UTC rather than end of day in the promotion's configured timezone
- **BUG-1290:** After removing items below min spend, discount stayed applied until page refresh
- Percentage discounts on odd subtotals (e.g. 33.33) must round half-up to 2dp — Pricing Service has had rounding drift before

---

## Existing Test Conventions

**Test framework:** RestAssured 5 + JUnit 5, Maven  
**Naming convention:** `<action>_<condition>_<expectedResult>` (e.g. `applyPromo_expiredCode_returns422`)  
**Test data approach:** `CartTestData` factory creates a fresh cart and a fresh promo per test via the test-support API; nothing relies on seeded data  
**Existing test file to follow as a pattern:** `src/test/java/com/example/cart/AddToCartTest.java`

---

## Scope of This Script

**In scope:**
- Apply and remove promo code via the Cart API
- All documented error states
- Totals calculation and capping
- Auto-removal when min spend no longer met

**Out of scope (covered elsewhere or deferred):**
- Promo usage counter increment on order placement (Orders suite)
- Promo creation/admin endpoints (Promotions team's suite)
- UI display of discount (Cypress suite)
