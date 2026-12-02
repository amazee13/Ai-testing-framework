# Stage 3 — Real-Behaviour Validation Log

Use this while implementing the approved stubs from Stage 2. The LLM drafts; the application decides. Every assertion the LLM suggests is checked against **observed** behaviour before it goes into the suite.

---

## 1. Per-Stub Prompt

Run this once per stub (or per small group of related stubs). Keep the Stage 1 context in the conversation.

```
Here is an approved test stub from our suite:

[Paste one stub, including its comment]

Suggest:
1. The test data needed (use our test data approach: [factory / fixtures / etc.])
2. The request(s) to send
3. The assertions to make on the response — status code, body fields, headers, side effects

For each assertion, say whether it comes from the requirements, the API contract,
or is an assumption. Flag anything you are unsure of.
```

Asking the LLM to label the source of each assertion makes assumptions easy to spot — those are the ones most likely to be wrong.

---

## 2. Validation Log

Record every suggestion — **including the ones you rejected**. Rejected suggestions are where the documentation and the real system disagree, and that is valuable knowledge for the team.

| Stub | LLM suggestion | Source claimed (req / contract / assumption) | Observed behaviour | Verdict | Final assertion |
|------|----------------|---------------------------------------------|--------------------|---------|-----------------|
| | | | | ✅ Accepted / ✏️ Corrected / ❌ Rejected | |

**How to observe real behaviour:**
- Send the request manually (Postman, curl, Swagger UI) against the test environment
- Check the database / downstream system for side effects, not just the HTTP response
- Check logs for warnings that the response hides
- Ask the developer when behaviour looks wrong — it may be a bug, not a test problem

---

## 3. Documentation vs Reality Discrepancies

When the app behaves differently from the docs, decide which is wrong. Don't silently encode a bug as expected behaviour.

| Discrepancy | Documented | Observed | Decision (bug raised / docs updated / accepted as-is) | Ticket |
|-------------|------------|----------|------------------------------------------------------|--------|
| | | | | |

---

## 4. Completion Checklist

- [ ] Every stub from the approved Stage 2 structure is implemented (or explicitly deferred with a reason)
- [ ] Every assertion has been checked against observed behaviour
- [ ] No assertion relies on an "assumption" that hasn't been verified
- [ ] Discrepancies have been raised as bugs or documented
- [ ] Test data is created and cleaned up by the test (no reliance on pre-existing records unless that is the team convention)
- [ ] Tests pass locally against the target environment

**Engineer:**  
**Date:**  
