# Tasks

## 1. Project setup

- [ ] 1.1 Add Room (KSP), Navigation Compose, ViewModel Compose, and Koin to `libs.versions.toml` and `app/build.gradle.kts`; verify `./gradlew :app:assembleDebug` succeeds
- [ ] 1.2 Create `MyExpenseApplication` with Koin startup and register it in the manifest; verify app launches without DI errors

## 2. Ledger (data layer)

- [ ] 2.1 Define Room entities, DAOs, and database with `transactions` (including `category` enum) and `account_balance` tables; verify database builds via compile
- [ ] 2.2 Implement `LedgerRepository` with atomic add, edit, delete, and balance init at zero; verify unit tests cover credit, debit, edit reversal, and delete reversal
- [ ] 2.3 Expose `Flow` for balance, transaction lists (all and latest five), optional category filter, and debit sum by category; verify repository tests for filter list and aggregate sum

## 3. Navigation shell

- [ ] 3.1 Add NavHost in `MainActivity` with routes home, transactions, add, edit; verify back stack pops correctly between screens

## 4. Home (MVI + UI)

- [ ] 4.1 Implement `HomeViewModel` (MVI) loading balance and recent five from repository; verify ViewModel unit test for empty and populated states
- [ ] 4.2 Implement `HomeScreen` with balance header, list, View all, and FAB (no balance edit, no long-press); verify Compose UI test or manual check shows five newest items only

## 5. Transaction history (MVI + UI)

- [ ] 5.1 Implement `TransactionHistoryViewModel` with full list, category filter state, filtered debit total, and delete intent; verify ViewModel tests for filter selection, total sum, and delete confirmation with fake repository
- [ ] 5.2 Implement `TransactionHistoryScreen` with category filter controls, conditional filtered total header, long-press edit/delete menu, and delete dialog; verify filtered list and total match seeded data (Compose or manual check)

## 6. Transaction entry (MVI + UI)

- [ ] 6.1 Implement shared `TransactionFormViewModel` for add and edit with validation (title, positive amount, type, category required for debit); verify validation unit tests block invalid saves and missing debit category
- [ ] 6.2 Implement full-screen `AddTransactionScreen` and `EditTransactionScreen` with category selector for debits only; verify saving debit persists category, credit defaults to miscellaneous, and balance rules still hold (integration test)

## 7. Integration

- [ ] 7.1 Wire Koin modules for database, repository, and all ViewModels; verify end-to-end flow: add debit with category → filter history by that category → total matches → long-press delete restores balance and total updates

## Workflow follow-up

- Archive the change after review using `openspec archive` when implementation matches specs.