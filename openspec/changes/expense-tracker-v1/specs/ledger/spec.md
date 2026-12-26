# Spec Delta

## Purpose

Defines how the app stores transactions locally and maintains a remaining balance that reflects only credit and debit entries.

## ADDED Requirements

### Requirement: Initial balance is zero

The system SHALL initialize the stored remaining balance to zero when no ledger data exists.

#### Scenario: First launch

- **WHEN** the user opens the app for the first time with an empty local store
- **THEN** the remaining balance displayed is zero

### Requirement: Credit increases balance

The system SHALL increase the remaining balance by the credit amount when a credit transaction is recorded.

#### Scenario: Add credit

- **WHEN** the user saves a credit transaction with a positive amount
- **THEN** the remaining balance increases by that amount and the transaction is persisted

### Requirement: Debit decreases balance

The system SHALL decrease the remaining balance by the debit amount when a debit transaction is recorded.

#### Scenario: Add debit

- **WHEN** the user saves a debit transaction with a positive amount
- **THEN** the remaining balance decreases by that amount and the transaction is persisted

### Requirement: Edit transaction adjusts balance

The system SHALL update the remaining balance to reflect the difference when an existing transaction is edited.

#### Scenario: Change debit amount

- **WHEN** the user edits a debit transaction to a different positive amount
- **THEN** the remaining balance is adjusted by reversing the prior debit effect and applying the new debit effect

### Requirement: Delete transaction reverses balance effect

The system SHALL reverse the balance effect of a transaction when that transaction is deleted.

#### Scenario: Delete credit

- **WHEN** the user deletes a credit transaction
- **THEN** the transaction is removed and the remaining balance decreases by the deleted credit amount

### Requirement: Balance is not edited independently

The system SHALL NOT provide a user-facing action that sets or overwrites the remaining balance without creating, updating, or deleting a transaction.

#### Scenario: No manual balance set

- **WHEN** the user is on the home screen
- **THEN** there is no control to manually type a new remaining balance

### Requirement: Transaction record fields

Each persisted transaction SHALL include a positive monetary amount, a type of credit or debit, a title, an optional note, a category, and a creation timestamp used for ordering.

#### Scenario: Saved transaction content

- **WHEN** the user saves a transaction with title and amount
- **THEN** the stored record includes that title, amount, type, category, and a timestamp

### Requirement: Expense category values

Each transaction category SHALL be exactly one of: food, travel, personal, group, housing, or miscellaneous.

#### Scenario: Debit with category

- **WHEN** the user saves a debit transaction with a selected category
- **THEN** the stored category is one of the six allowed values

### Requirement: Credit category default

When a credit transaction is recorded without a user-selected category, the system SHALL persist the category as miscellaneous.

#### Scenario: Save credit

- **WHEN** the user saves a credit transaction
- **THEN** the stored category is miscellaneous