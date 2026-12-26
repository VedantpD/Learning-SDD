# Spec Delta

## Purpose

The transaction history screen lists all recorded credits and debits and lets the user correct or remove past entries.

## ADDED Requirements

### Requirement: List all transactions

The transaction history screen SHALL display all persisted transactions ordered by newest first.

#### Scenario: Full list

- **WHEN** the user opens the transaction history screen
- **THEN** every stored transaction is shown in reverse chronological order

### Requirement: Long-press actions

The transaction history screen SHALL offer edit and delete actions when the user long-presses a transaction row.

#### Scenario: Open action menu

- **WHEN** the user long-presses a transaction in the history list
- **THEN** the app presents options to edit or delete that transaction

### Requirement: Navigate to edit

Choosing edit from the long-press menu SHALL open the full-screen edit flow for that transaction.

#### Scenario: Edit existing

- **WHEN** the user chooses edit for a transaction
- **THEN** the app opens the edit-transaction screen prefilled with that transaction

### Requirement: Confirm delete

Choosing delete from the long-press menu SHALL ask for confirmation before removing the transaction.

#### Scenario: Delete with confirmation

- **WHEN** the user chooses delete and confirms
- **THEN** the transaction is removed and the remaining balance is updated per ledger rules

#### Scenario: Cancel delete

- **WHEN** the user chooses delete and cancels confirmation
- **THEN** the transaction remains unchanged

### Requirement: Filter by expense category

The transaction history screen SHALL let the user filter the list to transactions matching a selected category from food, travel, personal, group, housing, or miscellaneous, and SHALL provide a way to clear the filter to show all transactions.

#### Scenario: Apply category filter

- **WHEN** the user selects a category filter
- **THEN** only transactions with that category are shown in newest-first order

#### Scenario: Clear category filter

- **WHEN** the user clears the category filter
- **THEN** all transactions are shown in newest-first order

### Requirement: Filtered debit total

When a category filter is active, the transaction history screen SHALL display above the list the total sum of debit amounts for transactions currently shown in the filtered list.

#### Scenario: Total for filtered expenses

- **WHEN** the user filters by a category that has debit transactions
- **THEN** the screen shows the sum of those debit amounts at the top of the list

#### Scenario: No total when unfiltered

- **WHEN** no category filter is active
- **THEN** the filtered debit total is not shown