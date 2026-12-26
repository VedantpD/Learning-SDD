# Design

## Context

The app module is a Compose + Material 3 shell with no persistence or navigation. See `proposal.md` for scope. Requirements live in the change delta specs under `specs/*/spec.md`.

## Goals / Non-Goals

**Goals:**

- Single-app-module structure with clear layers: UI (MVI) → repository → Room.
- Correct balance under concurrency via atomic database transactions on every ledger mutation.
- Reactive UI: balance and lists update from `Flow` observations.

**Non-Goals:**

- Cloud sync, multi-account, custom/user-defined categories, budgets, export, widgets, biometrics.
- Manual balance override or opening-balance onboarding.
- Long-press actions on the home transaction preview.

## Decisions

### Monetary representation

Store amounts as integer **minor units** (e.g. cents) in `Long` to avoid floating-point error. UI formats with locale-aware currency (default device locale; single currency for v1).

*Alternative:* `BigDecimal` in Room — heavier; not needed for v1.

### Balance storage

Maintain a singleton `balance` row (id fixed, e.g. `1`) updated inside the same Room `@Transaction` as transaction insert/update/delete.

*Alternative:* Derived balance `SUM(credits) - SUM(debits)` — simpler audit but slower for large lists; stored balance matches spec focus on fast home display.

### Ledger mutation rules

| Operation | Steps in one DB transaction |
|-----------|------------------------------|
| Add credit | `balance += amount`; insert txn |
| Add debit | `balance -= amount`; insert txn |
| Edit | reverse old type/amount on balance; update row; apply new type/amount |
| Delete | reverse effect; delete row |

Repository exposes suspend functions; ViewModels call from `viewModelScope`.

### Expense categories

Fixed enum (stored as string or Room enum): `FOOD`, `TRAVEL`, `PERSONAL`, `GROUP`, `HOUSING`, `MISCELLANEOUS`.

- **Debit (expense):** User MUST pick exactly one category on add/edit (required field in form when type is debit).
- **Credit:** No category picker in UI; persist `MISCELLANEOUS` so every row has a value for schema consistency and future filtering.

Category does not affect balance math—only amount and type do.

### Room schema

- `transactions`: `id`, `amountMinor`, `type` (enum/string), `category` (enum/string), `title`, `note` (nullable), `createdAtEpochMs`
- `account_balance`: `id`, `balanceMinor`

Indices: `createdAtEpochMs` descending for list queries; `category` for filtered queries.

DAO additions:

- `observeTransactions(category?)` — all when `null`, else `WHERE category = :category` (newest first).
- `sumDebitAmountByCategory(category)` — `SUM(amountMinor) WHERE type = DEBIT AND category = :category` for filtered total (return `0` when empty).

### Transaction history filter and total

`TransactionHistoryViewModel` state includes `selectedCategory: ExpenseCategory?` (`null` = no filter, show all).

- Filter chips or dropdown for the six labels plus **All**.
- When `selectedCategory != null`, header shows **Total** formatted as sum of **debit** amounts in the filtered list (expense total for that label). Credits in the list (unusual) are listed but excluded from the total.
- When filter is **All**, do not show the category total header (only the list).

MVI intents: `OnCategoryFilterSelected(category?)`.

### Architecture: MVI per screen

Each feature defines:

- `*State` (data class, immutable)
- `*Intent` / `*Event` (user actions)
- `*Effect` (navigation, snackbars) consumed once in Compose

ViewModel: `onIntent(intent)` → `reduce` → `_state.update`; effects via `Channel` or `SharedFlow`.

Screens: `Home`, `TransactionHistory`, `AddTransaction`, `EditTransaction` (add/edit may share one composable with mode).

### Navigation

Jetpack Navigation Compose routes:

- `home` — start destination
- `transactions`
- `transaction/add`
- `transaction/edit/{transactionId}`

Home FAB → `transaction/add`; View all → `transactions`; edit → `transaction/edit/{id}` with pop after save.

### Dependency injection (Koin)

- `Application` subclass starts Koin.
- Modules: `databaseModule` (Room, DAOs), `repositoryModule`, `viewModelModule` (feature ViewModels).
- Compose: `koinViewModel()` in screens.

### UI conventions

- Material 3 `Scaffold`, FAB on home only.
- Credits and debits visually distinct (color and/or sign prefix).
- Show category label on debit rows in history (and optionally home preview); entry form shows category selector only when type is debit.
- Delete confirmation: `AlertDialog`.
- Long-press on history: `DropdownMenu` or modal bottom sheet (actions only on history screen).

### Gradle additions

Room + KSP plugin, Navigation Compose, `lifecycle-viewmodel-compose`, Koin BOM (`koin-android`, `koin-androidx-compose`). Enable Kotlin serialization or type-safe nav optional later — use string routes with `NavType.Long` for edit id in v1.

## Risks / Trade-offs

- **Negative balance** — Debits can drive balance below zero; spec allows it. Mitigation: optional visual warning in UI (non-blocking); no hard block unless product asks later.
- **Edit race** — User edits same txn twice quickly. Mitigation: single source of truth via Room flows; last write wins.
- **Amount input** — Free-text parsing errors. Mitigation: dedicated decimal input with validation in ViewModel before repository call.

## Migration Plan

Greenfield: no data migration. Ship replaces template UI. First install starts balance `0` and empty transactions table via Room `fallbackToDestructiveMigration` acceptable for v1 only.

## Open Questions

- None blocking v1 implementation.