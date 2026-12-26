# Spec Delta

## Purpose

Full-screen flows let users create new credit or debit entries and update existing ones with validated input.

## ADDED Requirements

### Requirement: Full-screen add flow

The add-transaction experience SHALL occupy a full screen, not an overlay sheet on the home screen.

#### Scenario: Add presentation

- **WHEN** the user starts adding a transaction from home
- **THEN** the add UI is shown as a dedicated full screen

### Requirement: Full-screen edit flow

The edit-transaction experience SHALL occupy a full screen with fields prefilled from the selected transaction.

#### Scenario: Edit presentation

- **WHEN** the user opens edit for an existing transaction
- **THEN** the edit UI is shown as a dedicated full screen with existing values

### Requirement: Transaction type selection

The entry screen SHALL require the user to choose credit or debit before saving.

#### Scenario: Save credit

- **WHEN** the user selects credit, enters a valid positive amount and title, and saves
- **THEN** a credit transaction is recorded and balance increases

#### Scenario: Save debit

- **WHEN** the user selects debit, chooses one expense category, enters a valid positive amount and title, and saves
- **THEN** a debit transaction is recorded with that category and balance decreases

### Requirement: Expense category for debits

When the transaction type is debit, the entry screen SHALL require the user to select exactly one category from food, travel, personal, group, housing, or miscellaneous before saving.

#### Scenario: Debit without category

- **WHEN** the user selects debit and attempts to save without a category
- **THEN** the save is blocked and the user is informed a category is required

#### Scenario: Edit debit category

- **WHEN** the user edits a debit transaction and changes the category
- **THEN** the updated record stores the new category and balance follows amount and type rules only

### Requirement: No category picker for credits

When the transaction type is credit, the entry screen SHALL NOT require or display expense category selection.

#### Scenario: Credit entry

- **WHEN** the user selects credit on the entry screen
- **THEN** no expense category picker is shown

### Requirement: Validate amount before save

The entry screen SHALL prevent saving when the amount is missing, zero, or negative.

#### Scenario: Invalid amount

- **WHEN** the user attempts to save with an invalid amount
- **THEN** the save is blocked and the user is informed the amount is invalid

### Requirement: Title required

The entry screen SHALL require a non-empty title before saving.

#### Scenario: Missing title

- **WHEN** the user attempts to save with an empty title
- **THEN** the save is blocked and the user is informed the title is required