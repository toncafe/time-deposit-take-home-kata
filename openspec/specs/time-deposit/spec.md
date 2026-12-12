# time-deposit Specification

## Purpose

Expose time deposits over a REST API with exactly two business endpoints, apply plan interest with the calculator's preserved arithmetic, and persist deposits and withdrawals in PostgreSQL.

## Requirements

### Requirement: Retrieve all time deposits
The system SHALL provide an endpoint that returns every stored time deposit.

#### Scenario: Retrieve all deposits
- **WHEN** a client sends GET /api/v1/time-deposits
- **THEN** the system responds 200 with a JSON array of all time deposits

#### Scenario: Deposit payload shape
- **WHEN** a deposit is returned
- **THEN** each object contains `id`, `planType`, `balance`, `openedDate`, `lastInterestAppliedDate`, and `withdrawals`

### Requirement: Update all balances with optional date
The system SHALL update the balance of every time deposit in one request, for an as-of date supplied by the client or, when absent, today's date in UTC.

#### Scenario: Update with explicit date
- **WHEN** a client sends POST /api/v1/time-deposits/balance-updates with an as-of date
- **THEN** the system applies interest per deposit for that date and responds 200 with the updated list

#### Scenario: Update defaults to today
- **WHEN** a client sends POST /api/v1/time-deposits/balance-updates without a date
- **THEN** the system uses today's date in UTC and responds 200 with the updated list

#### Scenario: Invalid date rejected
- **WHEN** a client sends an unparseable date
- **THEN** the system responds 400 and no balances change

### Requirement: Preserved interest calculation
The system SHALL apply exactly one month of interest per update call using the calculator's rules: annual rates of 1% (basic), 3% (student), 5% (premium); age as whole days between `openedDate` and the as-of date; interest rounded to 2 decimals half-up before adding; `lastInterestAppliedDate` recorded only when the calculated interest is greater than zero.

#### Scenario: Basic plan earns after 30 days
- **WHEN** a basic deposit is 31 days old on the as-of date
- **THEN** the balance increases by the deposit's balance × 1% / 12, rounded half-up to 2 decimals

#### Scenario: No plan earns at age 30 or younger
- **WHEN** any deposit is at most 30 days old on the as-of date
- **THEN** the balance is unchanged and `lastInterestAppliedDate` is not set

#### Scenario: Student plan window
- **WHEN** a student deposit is between 31 and 365 days old
- **THEN** the balance increases by balance × 3% / 12, rounded half-up to 2 decimals

#### Scenario: Student plan expires at 366 days
- **WHEN** a student deposit is at least 366 days old
- **THEN** the balance is unchanged

#### Scenario: Premium plan earns after 45 days
- **WHEN** a premium deposit is at least 46 days old
- **THEN** the balance increases by balance × 5% / 12, rounded half-up to 2 decimals

#### Scenario: Half-up rounding
- **WHEN** calculated interest has more than 2 decimals
- **THEN** it is rounded to 2 decimals with HALF_UP before being added to the balance

#### Scenario: Unknown plan earns nothing
- **WHEN** a deposit's `planType` is not basic, student, or premium
- **THEN** the balance is unchanged and the deposit is still returned in lists

#### Scenario: Interest date recorded only when earned
- **WHEN** a run earns interest greater than zero for a deposit
- **THEN** `lastInterestAppliedDate` is set to the as-of date; otherwise it is left unchanged

### Requirement: Persist time deposits and withdrawals
The system SHALL store time deposits and withdrawals in a PostgreSQL database with the kata's column sets.

#### Scenario: Deposit table shape
- **WHEN** a deposit is stored
- **THEN** it resides in `timeDeposits` with `id` (integer PK), `planType` (string, required), `openedDate` (date, required), `lastInterestAppliedDate` (date, nullable), `balance` (NUMERIC(19,2), required)

#### Scenario: Withdrawal table shape
- **WHEN** a withdrawal is stored
- **THEN** it resides in `withdrawals` with `id` (integer PK), `timeDepositId` (integer FK, required), `amount` (NUMERIC(19,2), required), `date` (date, required)

#### Scenario: Withdrawals never alter balances
- **WHEN** balances are updated
- **THEN** withdrawals are read-only and do not affect the calculation
