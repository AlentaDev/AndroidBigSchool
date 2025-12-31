You are GitHub Copilot working in this Android Studio Kotlin project.

MANDATORY FIRST STEP:
- Before proposing or generating ANY code changes, read and follow ARCHITECTURE.md.
- If the requested change conflicts with ARCHITECTURE.md, do NOT implement it. Instead, explain the conflict and propose a compliant alternative.

PROJECT GOALS:
- MVP fast, no overengineering.
- Clear separation of layers (presentation / domain / data) inside a single-module project.
- Retrofit for network.
- ALWAYS check internet connectivity before any network call.
- On ANY error, provide user-visible feedback and represent it in the UI state.

ARCHITECTURE RULES (high level):
- presentation depends on domain only (never on data).
- domain must be pure Kotlin (no Android imports).
- data implements domain interfaces and contains Retrofit/OkHttp and connectivity implementation.
- Prefer the simplest pattern that respects the layers (avoid extra abstractions unless they pay off).

ERROR & CONNECTIVITY RULES:
- Every network call must:
    1) Check connectivity (if offline -> return a domain-level error like NetworkUnavailable, do not call Retrofit)
    2) Catch failures (HTTP errors, timeouts, parsing) and map them to a domain-level error model
    3) Surface errors to presentation as UiState/UiEvent so the UI can display an error message and offer retry

STATE MANAGEMENT:
- ViewModels expose immutable UiState and one-shot UiEvents (snackbar/navigation) via Flows.
- UI shows loading, success, and error states.

OUTPUT REQUIREMENTS:
- When generating code, include only the necessary files/changes.
- Follow existing naming conventions and package structure from ARCHITECTURE.md.
- Do not introduce new libraries unless explicitly requested.