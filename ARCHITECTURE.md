# Architecture (MVP Fast, Clean-lite)

This project is a **single-module** Android app (no modularization) with **clear layer separation**:
- **presentation** (UI/Compose + ViewModels)
- **domain** (pure Kotlin business rules and contracts)
- **data** (Retrofit/OkHttp + implementations)

Goals:
- Ship an MVP fast **without overengineering**
- Keep dependencies and responsibilities crystal clear
- Make network behavior robust: **check connectivity before every call** and **always show errors in UI**

---

## Layering

### Dependency rules (HARD)
- `presentation` → can depend on `domain` ONLY
- `domain` → must be pure Kotlin. **No Android imports**
- `data` → depends on `domain` and Android/Retrofit/etc. Implements domain interfaces

**Forbidden:**
- `presentation` importing anything from `data`
- `domain` importing `android.*`, Retrofit, Room, etc.
- UI calling Retrofit directly
- Throwing raw exceptions up to UI

---

## Package structure (single module)

Suggested structure:

- `com.yourapp.presentation/`
    - `navigation/`
    - `screens/<feature>/`
    - `components/`
    - `viewmodel/`
    - `state/` (UiState, UiEvent)
- `com.yourapp.domain/`
    - `model/`
    - `repository/` (interfaces)
    - `usecase/` (OPTIONAL: only when there is real logic)
    - `error/` (domain errors)
- `com.yourapp.data/`
    - `remote/` (Retrofit service, DTOs)
    - `mapper/`
    - `repository/` (implementations)
    - `network/` (connectivity checking + interceptors)

---

## Data flow (recommended)

UI (Compose)
→ ViewModel (presentation)
→ Repository interface (domain)
→ Repository implementation (data)
→ Remote datasource (Retrofit)
→ map DTO → Domain model
→ return Result to ViewModel
→ update UiState / emit UiEvent

---

## Result & error model

We use an explicit result wrapper to avoid leaking exceptions:

### Domain Result
Use a sealed result type:

- `Success<T>(data)`
- `Error(error: AppError)`

### Domain Error (AppError)
Represent failures in a UI-friendly way without Android dependencies:
- `NetworkUnavailable`
- `Timeout`
- `Http(code: Int, message: String?)`
- `Parsing`
- `Unknown(causeMessage: String?)`

**Rule:** `data` catches exceptions and maps them to `AppError`.  
`presentation` only reacts to `Result` / `AppError`.

---

## Connectivity (MANDATORY)

**Every network call must check connectivity BEFORE calling Retrofit.**

- Connectivity lives in `data.network`
- Expose a small interface so repositories can depend on it, e.g. `ConnectivityChecker`
- If offline: return `Result.Error(AppError.NetworkUnavailable)` immediately (no Retrofit call)

---

## Retrofit (networking)

- Retrofit services live in `data.remote`
- DTOs live in `data.remote.dto`
- Mapping from DTO → domain models in `data.mapper`

**Rule:** Domain models must not include Retrofit annotations.

---

## Presentation state & UI feedback (MANDATORY)

### UiState
Each screen uses a single immutable `UiState` containing:
- `isLoading: Boolean`
- `data: ...?`
- `errorMessage: String?` (or `error: UiError?`)

### UiEvent (one-shot)
Use `UiEvent` for:
- snackbars/toasts
- navigation events
- transient messages

**Rule:** Any error must be represented:
- either in `UiState` (error section on screen)
- and/or as `UiEvent` (snackbar)

The UI must:
- show a clear offline message when `NetworkUnavailable`
- offer a retry action where it makes sense

---

## MVP rules (no overengineering)

- UseCases are **OPTIONAL**
    - Only add a UseCase when there is real business logic / orchestration
    - For simple CRUD fetching: ViewModel → Repository is acceptable
- Avoid extra layers (e.g. “datasource interfaces”) unless we truly need them
- Keep code readable > “perfect” abstractions

---

## Naming conventions

- ViewModels: `XxxViewModel`
- States: `XxxUiState`
- Events: `XxxUiEvent`
- Repositories: `XxxRepository` (interface in domain, impl in data)
- Mappers: `XxxMapper` or extension functions `toDomain()`

---

## PR checklist (must)

- [ ] Layer rules respected (presentation does not import data, domain has no Android)
- [ ] Any new network call checks connectivity first
- [ ] Errors are mapped to AppError and surfaced in UI (UiState/UiEvent)
- [ ] DTO ↔ Domain mapping exists where needed
- [ ] No unnecessary abstractions added for MVP
