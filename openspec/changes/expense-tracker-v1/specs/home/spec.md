# Spec Delta

## Purpose

The home dashboard shows current balance, a preview of recent activity, and entry points to add a transaction or open full history.

## ADDED Requirements

### Requirement: Display remaining balance

The home screen SHALL display the current remaining balance prominently at the top.

#### Scenario: Balance visible

- **WHEN** the user views the home screen
- **THEN** the remaining balance from the ledger is shown at the top

### Requirement: Show five most recent transactions

The home screen SHALL list up to the five most recent transactions ordered by newest first.

#### Scenario: Recent activity

- **WHEN** the user has more than five transactions
- **THEN** the home screen shows only the five with the latest timestamps

#### Scenario: Fewer than five transactions

- **WHEN** the user has fewer than five transactions
- **THEN** the home screen shows all of them in newest-first order

### Requirement: View all navigation

The home screen SHALL provide a control labeled for viewing all transactions that navigates to the full transaction history screen.

#### Scenario: Open history

- **WHEN** the user activates the view-all control
- **THEN** the app opens the transaction history screen

### Requirement: Add transaction from home

The home screen SHALL provide a floating action control that navigates to the full-screen add-transaction flow.

#### Scenario: Start add flow

- **WHEN** the user activates the floating action on home
- **THEN** the app opens the add-transaction screen

### Requirement: Home transaction preview is read-only

Transaction rows on the home screen SHALL NOT support long-press edit or delete actions.

#### Scenario: No long-press on home

- **WHEN** the user long-presses a transaction on the home screen
- **THEN** no edit or delete menu is shown