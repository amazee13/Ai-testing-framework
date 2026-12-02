# Worked Example — RestAssured + Java

This example takes one fictional feature, **Apply Promo Code to Cart**, through all four stages of the framework. The feature, API and systems are invented for illustration; the process is the real thing.

Read the files in order:

| Stage | File | What it shows |
|-------|------|---------------|
| 1 | [`01-context.md`](./01-context.md) | A completed Stage 1 context template |
| 2 | [`02-structure-review.md`](./02-structure-review.md) | The LLM's stub output, the traceability check, and the gaps the reviewer caught |
| 2 → code | [`ApplyPromoCodeStubsTest.java`](./src/test/java/com/example/cart/ApplyPromoCodeStubsTest.java) | The approved stubs |
| 3 | [`03-validation-log.md`](./03-validation-log.md) | LLM assertion suggestions — accepted, corrected and rejected — against observed behaviour |
| 4 | [`04-hardening.md`](./04-hardening.md) | Flaky-test triage, integration scenarios added, CI checklist |
| Final | [`ApplyPromoCodeTest.java`](./src/test/java/com/example/cart/ApplyPromoCodeTest.java) | The finished suite |

## Running it

The example targets a fictional API, so it will not pass out of the box. To try it against your own service, set the base URL and adapt the endpoints:

```bash
mvn test -Dapi.baseUrl=https://your-test-env.example.com
```

Requires Java 17+ and Maven 3.8+.

## What to notice

- **Stage 2:** the LLM's first structure missed two past bugs and one integration failure mode. The reviewer caught them because the traceability table forced every bug to map to a stub.
- **Stage 3:** the docs said an expired code returns `400`; the real service returns `422`. The LLM followed the docs. The log records both, and a docs ticket was raised.
- **Stage 4:** one test was flaky because it shared a promo code with another test that exhausted its usage limit. Fixed by creating a unique code per test.
