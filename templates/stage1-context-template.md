# Stage 1 — Context Loading Template

Copy this template before starting a new test scripting session. Fill in every section before passing it to the LLM.

---

## Feature

**Name:** [Feature or ticket name]  
**Type:** [ ] New feature  [ ] Change to existing feature  [ ] Bug fix  [ ] Integration  

**One-line description:** [What this feature does, in plain language]

---

## Requirements

[Paste the acceptance criteria, user story, or requirements here. If there's a spec document, paste the relevant section. Do not summarise — paste the actual text so the LLM works from what was agreed, not your paraphrase of it.]

---

## API / Interface Contract

[Paste the relevant API endpoints, request/response schemas, or UI contract. Include:
- Endpoint URL and method
- Required and optional fields
- Expected response codes
- Known error states and their codes]

---

## Integration Points

[List every other system or service this feature interacts with. For each one:]

| System | Type of interaction | Potential failure mode |
|--------|-------------------|----------------------|
| [Name] | [e.g. calls its API, reads from its DB] | [e.g. timeout, schema mismatch] |

---

## Known Edge Cases and Past Bugs

[List any known edge cases for this area of the application, and any bugs that have been raised in related functionality before. This prevents the LLM from generating test cases that miss known problem areas.]

- 
- 
- 

---

## Existing Test Conventions

**Test framework:** [e.g. RestAssured, Cypress, Pytest]  
**Naming convention:** [e.g. `test_<action>_<condition>_<expectedResult>`]  
**Test data approach:** [e.g. factory methods, fixtures, hardcoded values — link to example if one exists]  
**Existing test file to follow as a pattern:** [path or link]

---

## Scope of This Script

**In scope:**
- 
- 

**Out of scope (covered elsewhere or deferred):**
- 
- 

---

## LLM Prompt to Use at Stage 2

Once this template is complete, use the following prompt structure for Stage 2:

```
You are helping a QA engineer design the structure of a test suite for the following feature.

[Paste completed template above]

Generate a test suite structure with:
- Test class name
- Method stubs with descriptive names (do not write the implementation)
- Groupings: happy path, negative/edge cases, integration scenarios
- A comment in each stub describing what the test should verify

Do not write assertions yet. Write stubs only.
```
