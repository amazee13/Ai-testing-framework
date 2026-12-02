# Stage 4 — Integration Hardening Template

Use this once the Stage 3 suite passes locally. The goal is a suite that runs reliably in CI, every time, and fails only when something is actually broken.

---

## 1. Integration Reasoning Prompt

Here the LLM is used for **reasoning about failure**, not for writing code.

```
Here is a test suite for [feature] and the systems it integrates with:

[Paste the Stage 3 test class]
[Paste the "Integration Points" table from Stage 1]

Our CI environment: [e.g. Jenkins, shared staging, tests run in parallel, test DB reset nightly]

Identify likely failure points in this suite when it runs in CI. Specifically consider:
- Error handling: what happens when each integration point returns an error?
- Timeout behaviour: which calls could be slow, and how does the feature behave?
- State dependencies: which tests depend on data or state another test (or another team) could change?
- Cross-system data contracts: where could a schema or format change in another system break this feature?
- Test isolation: which tests would fail if run in parallel or in a different order?

For each, suggest whether it needs a new test, a change to an existing test, or a change to test setup.
```

---

## 2. Environment Run Log

Run the full suite in the target environment several times before committing to CI. A test that fails once in five runs is flaky.

| Run # | Environment | Passed | Failed | Failing tests | Notes |
|-------|-------------|--------|--------|---------------|-------|
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |

---

## 3. Flakiness Triage

| Test | Failure pattern | Root cause | Fix |
|------|----------------|------------|-----|
| | | | |

**Common root causes and fixes:**

| Root cause | Typical fix |
|-----------|-------------|
| Shared test data modified by another test | Create unique data per test; clean up in teardown |
| Asynchronous side effect checked too early | Poll with a timeout (e.g. Awaitility) instead of a fixed sleep |
| Test order dependency | Make each test set up its own preconditions |
| Environment data reset mid-run | Don't depend on seeded data; create what you need |
| Downstream service slow or unavailable | Stub/mock it for functional tests; keep a separate, clearly-labelled contract test against the real service |
| Time/date sensitivity | Inject or freeze the clock; avoid "today" in assertions |

---

## 4. New Scenarios from Integration Reasoning

| Suggested scenario | Accepted? | Implemented as |
|-------------------|-----------|----------------|
| | | |

New scenarios go back through Stage 3 validation before they are added — they are not exempt because they came late.

---

## 5. CI Integration Checklist

- [ ] Suite runs clean 5 times in a row in the target environment
- [ ] Tests are tagged/grouped so CI can run subsets (e.g. smoke vs full regression)
- [ ] Environment-specific config (base URL, credentials) comes from CI variables, not hardcoded
- [ ] No secrets committed to the repo
- [ ] Test reports are published by the pipeline (e.g. JUnit XML, Allure)
- [ ] Failures produce enough output to diagnose without re-running (request/response logged on failure)
- [ ] Suite runtime is acceptable for the pipeline stage it runs in
- [ ] Pipeline run verified green after merge

**Engineer:**  
**Date:**  
**Pipeline / job link:**  
