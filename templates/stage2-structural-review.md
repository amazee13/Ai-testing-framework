# Stage 2 — Structural Review Template

Use this after the Stage 1 context document is complete. The LLM produces the skeleton; **you** decide whether it is good enough to build on. Nothing moves to Stage 3 until this gate is signed off.

---

## 1. Generation Prompt

Paste this into your LLM along with the completed Stage 1 template:

```
You are helping a QA engineer design the structure of a test suite for the following feature.

[Paste completed Stage 1 template]

Generate a test suite structure with:
- Test class name
- Method stubs with descriptive names (do not write the implementation)
- Groupings: happy path, negative/edge cases, integration scenarios
- A comment in each stub describing what the test should verify

Follow the naming convention and framework given in "Existing Test Conventions".
Map every acceptance criterion and every listed past bug to at least one stub,
and put the criterion or bug reference in the stub comment.

Do not write assertions yet. Write stubs only.
```

---

## 2. Traceability Check

Fill this in from the LLM's output. Every requirement and every known bug must map to at least one stub. An empty "Covering stub(s)" cell is a gap.

| Requirement / AC / Past bug | Covering stub(s) | Gap? |
|-----------------------------|------------------|------|
| [AC1 …] | | |
| [AC2 …] | | |
| [Past bug …] | | |
| [Integration point …] | | |

---

## 3. Review Checklist

**Coverage**
- [ ] Every acceptance criterion maps to at least one stub
- [ ] Every past bug from Stage 1 has a regression stub
- [ ] Every integration point has at least one failure-mode stub (timeout, error response, schema mismatch)
- [ ] Boundary values are covered (min, max, just below, just above, empty, null)
- [ ] Auth / permission scenarios are covered, if relevant

**Correctness**
- [ ] No stub tests something that is out of scope (per Stage 1)
- [ ] No stub is based on a misreading of the requirements
- [ ] No duplicate stubs testing the same thing under different names

**Conventions**
- [ ] Class and method names follow the team's naming convention
- [ ] Groupings match how the team organises tests (tags, nested classes, separate files)
- [ ] Stub comments are specific enough that another engineer could implement them

---

## 4. Changes Made

Record what you changed and why. This is the most useful record for improving your Stage 1 context next time — repeated gaps usually mean the context was missing something.

| Change | Type (added / removed / renamed / regrouped) | Reason |
|--------|---------------------------------------------|--------|
| | | |

---

## 5. Sign-off

**Decision:** [ ] Approved  [ ] Approved with changes  [ ] Rejected — regenerate with improved context  
**Reviewer:**  
**Date:**  

If rejected: note what was missing from the Stage 1 context, update it, and regenerate. Do not patch a fundamentally wrong structure by hand.
