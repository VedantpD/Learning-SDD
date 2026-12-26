# Proposal

## Why

MyExpense is still a Compose template with no expense-tracking behavior. Users need a local-first way to record credits and debits, see a running balance, review or fix past entries, and understand spending by category—without manual balance edits that can drift from the ledger.

## What Changes

- Add Room-backed ledger: transactions (credit/debit) and a stored balance that starts at **0** and changes only through transaction add, edit, or delete.
- Add **Home** screen: read-only remaining balance, five most recent transactions, **View all** navigation, and a FAB to add a transaction.
- Add **Transaction history** screen: full list ordered by date; long-press to edit (full screen) or delete (with confirmation).
- Add **Transaction entry** screens (full screen): create and edit credit/debit with amount, title (optional note), and an **expense category** for debits (food, travel, personal, group, housing, miscellaneous).
- Add **Category filter** on the transaction history screen with a **filtered total** (sum of matching debit amounts) shown above the list when a category is selected.
- Wire **Jetpack Navigation**, **MVI** per feature screen, **Koin** for dependency injection, and Material 3 UI using the existing theme.
- **No** manual balance editing on home; **no** opening-balance onboarding (balance remains 0 until the first credit).

## Capabilities

### New Capabilities

- `ledger`: Local persistence, balance semantics, expense category on records, and atomic updates when transactions are created, updated, or deleted.
- `home`: Home dashboard showing balance and recent activity with navigation to full history and add flow.
- `transaction-history`: Complete transaction list with category filter, filtered debit total, long-press edit and delete.
- `transaction-entry`: Full-screen flows to add or edit a credit or debit transaction, including expense category for debits.

### Modified Capabilities

- _(none — no existing specs)_

## Impact

- **App module**: New packages for data, domain, UI, navigation, and DI; replace template `MainActivity` content with nav host and feature screens.
- **Dependencies**: Room (KSP), Navigation Compose, Lifecycle ViewModel Compose, Koin Android/Compose; likely Material icons extended.
- **Application class**: Koin startup and database singleton.
- **Testing**: Unit tests for balance math on edit/delete; filter aggregation and category persistence; optional DAO/repository tests.