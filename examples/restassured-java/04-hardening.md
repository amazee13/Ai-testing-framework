# Stage 4 — Integration Hardening: Apply Promo Code to Cart

> Worked example.

## Environment Run Log

| Run # | Environment | Passed | Failed | Failing tests | Notes |
|-------|-------------|--------|--------|---------------|-------|
| 1 | Staging (Jenkins agent) | 24 | 0 | — | |
| 2 | Staging (Jenkins agent) | 23 | 1 | `applyPromo_usageLimitReached_returns422` | Code accepted when it should be at limit |
| 3 | Staging (Jenkins agent) | 23 | 1 | `applyPromo_codeExpiringToday_…` | Run started 23:58 UTC |
| 4 | Staging, parallel forks = 4 | 22 | 2 | `applyPromo_usageLimitReached_…`, `applyPromo_validFixedCode_…` | |
| 5–9 (after fixes) | Staging, parallel forks = 4 | 25 | 0 | — | 5 consecutive clean runs (includes the new slow-service test) |

## Flakiness Triage

| Test | Failure pattern | Root cause | Fix |
|------|----------------|------------|-----|
| `applyPromo_usageLimitReached_returns422` | Intermittent, worse in parallel | Used shared seeded code `LIMITED1`; nightly reset restored its counter, and another team's tests also consumed it | Create a fresh promo per test with `usageLimit=1, usageCount=1` via `CartTestData` |
| `applyPromo_validFixedCode_appliesDiscount` | Only in parallel | Reused the same test buyer as the 409 test, and carts are one-per-buyer | Fresh buyer per test |
| `applyPromo_codeExpiringToday_…` | Failed near midnight UTC | Test computed "today" from the agent's clock in UTC; the promo uses `Europe/London` | Create promo with explicit `endsAt` = end of today in the promo's timezone, calculated in the test from a fixed `ZoneId` |

## Integration Reasoning — New Scenarios

Prompted with the suite and the Stage 1 integration table. The LLM suggested six scenarios; three were accepted.

| Suggested scenario | Accepted? | Implemented as |
|-------------------|-----------|----------------|
| Promotions Service slow but under timeout — totals still correct | ✅ | `applyPromo_promotionsServiceSlow_stillAppliesDiscount` (fault header `promotions-delay-2s`) |
| Pricing Service returns stale price after discount | ❌ | Out of scope — Pricing has its own contract tests |
| Orders Service reads `appliedPromo` shape | ✅ | Added JSON schema validation of the response (`cart-response-schema.json`) so shape changes are caught here |
| Concurrent apply of two codes on same cart | ✅ | Deferred to a dedicated concurrency suite; ticket QA-310 |
| Token expiry mid-request | ❌ | Covered by shared auth suite |
| Usage limit race between two buyers | ❌ | Usage increments at order placement — out of scope |

Accepted scenarios went back through Stage 3 validation before being added.

## CI Integration Checklist

- [x] 5 consecutive clean runs in staging with parallel forks
- [x] Tagged `@Tag("cart")` and `@Tag("regression")`; smoke subset tagged `@Tag("smoke")`
- [x] Base URL and credentials from Jenkins credentials/parameters (`-Dapi.baseUrl`, `API_TOKEN_BUYER_*`)
- [x] No secrets in repo
- [x] JUnit XML published via Surefire reports
- [x] Request/response logged on failure (`enableLoggingOfRequestAndResponseIfValidationFails`)
- [x] Runtime: 41s — fits the post-deploy regression stage
- [x] Pipeline green after merge
