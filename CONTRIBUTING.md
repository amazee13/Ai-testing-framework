# Contributing

Thanks for considering a contribution. This framework gets better every time someone applies it to a stack or context it wasn't originally built for.

## Most useful contributions

1. **Stage 1 templates for other application types** — mobile, API-only, microservices, event-driven/queue-based, data pipelines. Put them in `templates/stage1-variants/` named `stage1-<context>.md` (e.g. `stage1-mobile.md`).
2. **Stage 4 patterns for other CI environments** — GitHub Actions, GitLab CI, CircleCI, Azure DevOps. Put them in `templates/stage4-ci/` named `<ci-tool>.md`.
3. **Worked examples for other stacks** — Cypress, Playwright, Pytest, Karate, etc. Follow the layout of `examples/restassured-java/`: one markdown file per stage plus the resulting code.
4. **Field notes** — where the framework broke down for you, and what you changed. Open an issue tagged `field-notes`.

## Guidelines

- **Keep the four stages intact.** Adaptations should change *what goes into* a stage, not remove a stage or its human review gate.
- **Show real artefacts, not ideals.** If an example includes an LLM suggestion that you rejected in Stage 3, keep it in the validation log — the rejected suggestions are the most instructive part.
- **No proprietary information.** Strip internal URLs, credentials, customer data and company-specific identifiers from any templates or examples.
- **Tool-agnostic prompts.** Prompts in templates should work with any conversational LLM; avoid vendor-specific syntax.

## Process

1. Fork the repo and create a branch: `git checkout -b add/stage1-mobile-template`
2. Make your changes, and update the repository structure section in `README.md` if you add files
3. Open a pull request describing what you adapted and where you've used it in practice
