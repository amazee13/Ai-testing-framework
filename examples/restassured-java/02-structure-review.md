# Stage 2 — Structural Review: Apply Promo Code to Cart

> Worked example.

## LLM's first structure (summary)

The LLM returned 14 stubs in `ApplyPromoCodeTest`, grouped as Happy Path (3), Negative/Edge (9), Integration (2). The full approved version, after changes, is in [`ApplyPromoCodeStubsTest.java`](./src/test/java/com/example/cart/ApplyPromoCodeStubsTest.java).

---

## Traceability Check

| Requirement / AC / Past bug | Covering stub(s) | Gap? |
|-----------------------------|------------------|------|
| AC1 valid code applies discount | `applyPromo_validPercentCode_appliesDiscount`, `applyPromo_validFixedCode_appliesDiscount` | |
| AC2 case/whitespace insensitive | `applyPromo_lowercaseCode_appliesDiscount` | ⚠️ whitespace not covered → **added** `applyPromo_codeWithSurroundingWhitespace_appliesDiscount` |
| AC3 one code per cart | `applyPromo_secondCode_returns409` | ⚠️ didn't check first code still applied → **comment updated** |
| AC4 min spend | `applyPromo_belowMinSpend_returns422` | |
| AC5 expired / not active | `applyPromo_expiredCode_returns400`, `applyPromo_notYetActiveCode_returns422` | |
| AC6 usage limit | `applyPromo_usageLimitReached_returns422` | |
| AC7 cap at subtotal | `applyPromo_fixedDiscountExceedsSubtotal_capsGrandTotalAtZero` | |
| AC8 remove code | `removePromo_appliedCode_restoresTotals` | |
| AC9 auto-removal | — | ❌ **missing** → **added** `removeItem_subtotalFallsBelowMinSpend_autoRemovesPromo` |
| BUG-1188 lowercase | `applyPromo_lowercaseCode_appliesDiscount` | |
| BUG-1203 negative total | `applyPromo_fixedDiscountExceedsSubtotal_capsGrandTotalAtZero` | |
| BUG-1251 expiry timezone | — | ❌ **missing** → **added** `applyPromo_codeExpiringToday_isAcceptedUntilEndOfDayInPromoTimezone` |
| BUG-1290 stale discount | — | ❌ covered by new AC9 stub |
| Rounding | — | ❌ **missing** → **added** `applyPromo_percentOnOddSubtotal_roundsHalfUp` |
| Promotions Service down | `applyPromo_promotionsServiceUnavailable_returns503` | |
| Promotions Service unknown rule type | — | ❌ **missing** → **added** `applyPromo_unknownPromoRuleType_returnsHandledError` |
| Auth 401 / 403 | `applyPromo_noToken_returns401`, `applyPromo_otherBuyersCart_returns403` | |

---

## Changes Made

| Change | Type | Reason |
|--------|------|--------|
| `applyPromo_codeWithSurroundingWhitespace_appliesDiscount` | added | AC2 whitespace half was missed |
| `removeItem_subtotalFallsBelowMinSpend_autoRemovesPromo` | added | AC9 and BUG-1290 had no coverage |
| `applyPromo_codeExpiringToday_isAcceptedUntilEndOfDayInPromoTimezone` | added | BUG-1251 regression |
| `applyPromo_percentOnOddSubtotal_roundsHalfUp` | added | Known rounding drift with Pricing Service |
| `applyPromo_unknownPromoRuleType_returnsHandledError` | added | Integration failure mode in Stage 1 table had no stub |
| `applyPromo_secondCode_returns409` comment | updated | Must also verify first code remains applied |
| `applyPromo_promoUsageIncrementsOnApply` | removed | Out of scope — usage increments on order placement (Orders suite) |
| `applyPromo_unknownCart_returns404`, `applyPromo_unknownCode_returns404`, `applyPromo_blankCode_returns400` | regrouped | Moved from Happy Path to Negative — LLM had misgrouped them |

**Lesson for next Stage 1:** the LLM reliably covered ACs but skipped past bugs that weren't phrased as requirements. Next time, phrase each past bug as "Must not regress: …".

---

## Sign-off

**Decision:** [x] Approved with changes  
**Reviewer:** QA Engineer  
**Date:** —
