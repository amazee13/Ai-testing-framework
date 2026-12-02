# AI-Assisted Test Script Authoring: A 4-Stage Framework

A structured methodology for integrating large language models into QA workflows — cutting test script authoring time without sacrificing coverage or reliability.

---

## Background

Writing test scripts is one of the most time-consuming parts of a QA engineer's work. For every feature shipped, an engineer must read requirements, understand application behaviour, design test scenarios, write the actual script, and validate it against a real environment. On teams with fast release cadences, this bottleneck is felt most acutely: the demand for test coverage grows faster than the capacity to write it.

LLMs can generate plausible-looking test code quickly. The problem is that "plausible-looking" is not the same as "correct" or "useful." Without structure, AI-assisted scripting produces generic, shallow test cases that miss edge cases, misunderstand application context, and require as much rework as writing from scratch. The engineer ends up correcting AI output rather than authoring scripts, with no net time saving.

This framework addresses that gap. It structures the interaction between QA engineer and LLM into four distinct stages, each with a defined input, a defined output, and a clear human checkpoint. The result is scripts that are grounded in real application behaviour — with 60–70% less authoring time per feature compared to manual scripting alone.

---

## Repository Structure

```
.
├── README.md
├── LICENSE
├── CONTRIBUTING.md
├── templates/
│   ├── stage1-context-template.md          # Fill in before any generation
│   ├── stage2-structural-review.md         # Review gate checklist + prompt
│   ├── stage3-validation-log.md            # Per-assertion validation record + prompt
│   └── stage4-integration-hardening.md     # Run log, flakiness triage, CI checklist + prompt
└── examples/
    └── restassured-java/                   # A full worked example, stage by stage
        ├── README.md
        ├── 01-context.md
        ├── 02-structure-review.md
        ├── 03-validation-log.md
        ├── 04-hardening.md
        ├── pom.xml
        └── src/test/
            ├── java/com/example/cart/
            │   ├── ApplyPromoCodeStubsTest.java    # Stage 2 output (approved stubs)
            │   ├── ApplyPromoCodeTest.java         # Stage 3/4 output (final suite)
            │   ├── BaseApiTest.java                # Shared RestAssured config
            │   └── CartTestData.java               # Per-test data factory
            └── resources/schemas/
                └── cart-response-schema.json       # Contract check added in Stage 4
```

---

## The 4-Stage Framework

### Stage 1 — Context Loading

**Template:** [`templates/stage1-context-template.md`](./templates/stage1-context-template.md)

**What it is:** Before any script generation begins, the engineer assembles and structures the context the LLM will work from.

**What to load:**
- Feature requirements or acceptance criteria (from tickets, PRDs, or specs)
- Relevant API contracts or endpoint documentation
- Known edge cases and past bug patterns for this area of the application
- The existing test naming and structural conventions for the codebase
- Any integration points with other systems that this feature touches

**Why this stage matters:** LLMs generate test cases based on what they're given. A vague prompt produces generic coverage. A well-structured context prompt produces test cases that reflect the actual feature, its constraints, and its failure modes. This stage is where most of the quality investment happens — and it is entirely the engineer's work. The LLM hasn't written a single line yet.

**Output:** A context document or structured prompt ready to pass into Stage 2.

---

### Stage 2 — Structural Review

**Template:** [`templates/stage2-structural-review.md`](./templates/stage2-structural-review.md)

**What it is:** The LLM generates the structural skeleton of the test suite — class and method names, test groupings, happy-path and negative-path placeholders — which the engineer reviews and approves before any detailed scripting begins.

**What the LLM produces:**
- Test class and method stubs
- Scenario groupings (positive, negative, edge, integration)
- Placeholder comments for assertions and test data

**What the engineer does:**
- Validates that the structure covers the full scope of the feature
- Identifies gaps (missed scenarios, wrong groupings, misunderstood requirements)
- Approves, adjusts, or rejects the structure before moving forward

**Why this stage matters:** Catching scope gaps at the structural level is cheap. Catching them after detailed scripts are written is expensive. The review gate here prevents wasted effort and ensures the suite is designed correctly before time is invested in its implementation.

**Output:** An approved test structure, ready to be detailed.

---

### Stage 3 — Real-Behaviour Validation

**Template:** [`templates/stage3-validation-log.md`](./templates/stage3-validation-log.md)

**What it is:** The engineer fills in the actual test logic and assertions, using the LLM to suggest assertion patterns, but validating every suggestion against real application behaviour before accepting it.

**How it works:**
- For each test method stub, the engineer prompts the LLM to suggest assertion logic and test data
- Each suggestion is checked against how the application actually behaves — not just how it's documented
- Suggestions that reflect documentation but contradict observed behaviour are corrected
- The engineer retains full authorship of assertions; the LLM accelerates drafting

**Why this stage matters:** Applications behave in ways their documentation doesn't always capture. An LLM working from requirements alone will produce assertions that pass on paper but fail in practice. This stage is where domain knowledge — the engineer's understanding of real system behaviour — overrides AI confidence. It is non-negotiable.

**Output:** Detailed, validated test scripts with real assertions and test data.

---

### Stage 4 — Integration Hardening

**Template:** [`templates/stage4-integration-hardening.md`](./templates/stage4-integration-hardening.md)

**What it is:** The completed scripts are run against the real environment and integrated into the CI pipeline, with the LLM used to surface likely failure points around integration boundaries.

**What happens:**
- Scripts are executed in the target environment (staging, test, or against a mock)
- The LLM is prompted to suggest edge cases around: error handling, timeout behaviour, state dependencies, and cross-system data contracts
- Flaky tests are identified and stabilised before the suite is committed to CI
- The final suite is integrated into the pipeline and verified to run cleanly

**Why this stage matters:** A test suite that passes locally but fails in CI is not a test suite — it's noise. This stage closes the gap between script authoring and pipeline-ready delivery, and uses the LLM specifically for integration reasoning rather than code generation.

**Output:** A stable, CI-integrated test suite ready for production use.

---

## Results

Applied consistently across a high-cadence release pipeline (Buyer App — Dastgyr's primary consumer product), this framework produced:

- **60–70% reduction** in test script authoring time per feature
- **Zero post-deployment defects** across the period it was in use on the Buyer App
- Full adoption by the QA team, who continued using the methodology after the original author moved to a different team

The framework was built for RestAssured + Java and used alongside a CI/CD pipeline in Jenkins, but the four stages are tool-agnostic and have been applied to other test automation stacks without modification.

---

## How to Use This

You do not need a specific LLM or tool to apply this framework. It works with any conversational AI that can read structured input and generate code. What matters is the structure of the interaction, not the tool.

**To get started:**

1. Copy the [Stage 1 context template](./templates/stage1-context-template.md) for your next feature
2. Work through each stage sequentially using the templates in [`templates/`](./templates) — do not skip the review gates
3. Keep Stage 3 human-led: treat LLM assertions as drafts, not final
4. If you want to see what "good" looks like at each stage, walk through the [worked example](./examples/restassured-java)

**What this framework is not:**
- A way to remove QA engineers from the scripting process
- A shortcut past understanding application behaviour
- A guarantee of coverage — coverage is still the engineer's responsibility

The framework accelerates execution. The thinking that makes a test suite good is still yours.

---

## Related Writing

- [From Script Writer to Test Strategist: How AI Changed My QA Workflow](https://www.ministryoftesting.com) — Ministry of Testing

---

## Contributing

If you've adapted this framework for a different stack or context, pull requests are welcome. Specifically useful: Stage 1 context templates for different types of applications (mobile, API-only, microservices), and Stage 4 patterns for different CI environments. See [CONTRIBUTING.md](./CONTRIBUTING.md).

---

## Licence

MIT — use freely, attribution appreciated. See [LICENSE](./LICENSE).
