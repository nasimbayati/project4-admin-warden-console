# Neon Ark Warden Client

**Course:** COSC-4301-001 Modern Programming  
**Project:** Competency 4 - Project 4  
**Author:** Nasim Bayati  
**Date:** April 26, 2026  
**Version:** 2.0.0

**Acknowledgment:** This README was prepared with editing assistance from OpenAI Codex.

---

## Overview

The **Neon Ark Warden Client** is a Java console application for Project 4. It behaves like a client for the Neon Ark system, but it does not connect to a real backend or database.

Instead, the program:

- reads Warden and certification data from read-only CSV snapshot files
- displays the required menus and submenus
- validates user input using Project 3 field rules
- prints the simulated HTTP request that would be sent to a backend

This project is based on the Project 4 instructions and uses the Project 3 Warden design as the source for field names, lookup values, and validation rules.

---

## Rubric Alignment

This submission is built to match the Project 4 instructions and grading rubric directly.

- Java CLI only. No web framework UI and no browser dependency.
- No backend connection and no database connection.
- No file writing. The program reads snapshot CSV files only.
- Read-only CSV discipline is enforced in code. The CLI never appends, deletes, or rewrites snapshot rows.
- Project 3 Warden schema drives the field names, lookup values, and validation rules.
- `Add New Warden` is fully implemented with prompts, validation, duplicate checks, simulated request output, and simulated result output.
- `View All Wardens` is fully implemented using the read-only CSV snapshot.
- All other required actions are present and print directional simulated request details.
- Table output uses the exact database/CSV headers and displays full stored values instead of clipped values.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 8 | Programming language |
| Gradle 7.6.6 | Build tool |
| Gradle Wrapper | Consistent local execution |
| CSV files | Read-only snapshot data |
| PowerShell / Command Prompt | Local execution |

---

## Project Structure

```text
project4-admin-warden-console/
├── src/edu/acc/neonark/project4restart/
│   ├── api/
│   │   ├── SimulatedRequest.java
│   │   ├── SimulatedWardenApiClient.java
│   │   ├── WardenEndpoints.java
│   │   └── WardenRequestClient.java
│   ├── domain/
│   │   ├── AddWardenCommand.java
│   │   ├── CertificationRecord.java
│   │   ├── CertificationStatus.java
│   │   ├── ClearanceLevel.java
│   │   ├── EmploymentStatus.java
│   │   ├── IdentifierType.java
│   │   ├── Role.java
│   │   └── WardenRecord.java
│   ├── gateway/
│   │   ├── ReadOnlyCsvWardenGateway.java
│   │   └── WardenSnapshotGateway.java
│   ├── service/
│   │   ├── WardenOperations.java
│   │   └── WardenService.java
│   ├── ui/
│   │   └── WardenMenu.java
│   ├── util/
│   │   ├── InputRules.java
│   │   ├── JsonFormatter.java
│   │   └── TableFormatter.java
│   └── Main.java
├── data/
│   ├── wardens.csv
│   └── certifications.csv
├── gradle/wrapper/
├── .gitignore
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md
```

---

## Design

The program uses a simple layered structure:

- `ui` prints menus and gathers input
- `service` handles validation and project rules
- `gateway` reads the CSV snapshot files
- `api` builds simulated request output
- `domain` stores records and lookup values
- `util` contains shared helpers

The menu now talks to a service interface (`WardenOperations`) instead of depending directly on one concrete class. The service also talks to a request client interface (`WardenRequestClient`) instead of directly depending on one request builder. This keeps the parts separated more clearly and matches the modular design focus of the course.

---

## Main Menu

The top-level menu is:

1. Add New Warden
2. View Wardens
3. Update Warden
4. Manage Certifications
5. Deactivate / Terminate Warden
6. Exit

Submenus are included for viewing, updating, certification actions, and deactivate/terminate actions.

### View Flows

- View All Wardens
- View Warden by ID
- View Wardens by Employment Status
- View Wardens by Role
- View Certifications for a Warden

### Simulated Request Flows

- Add New Warden
- Update Role
- Update Clearance Level
- Update Employment Status
- Update Start Date
- Update End Date
- Update Email
- Add Certification
- Mark Certification Expired
- Remove Certification
- Deactivate Warden
- Terminate Warden

Each simulated action shows:

- action name
- required inputs
- validation rules
- HTTP method and endpoint
- JSON payload
- simulated result

---

## CSV Snapshot Data

The program uses these read-only files:

- `data/wardens.csv`
- `data/certifications.csv`

### Record Counts

| File | Records |
|---|---|
| `wardens.csv` | 20 |
| `certifications.csv` | 16 |

### Warden Columns

| Column |
|---|
| `warden_id` |
| `first_name` |
| `last_name` |
| `identifier_type_id` |
| `identifier_value` |
| `email` |
| `role_id` |
| `employment_status_id` |
| `clearance_level_id` |
| `start_date` |
| `end_date` |
| `created_at` |
| `updated_at` |

### Certification Columns

| Column |
|---|
| `certification_id` |
| `warden_id` |
| `certification_name` |
| `issue_date` |
| `expiration_date` |
| `certification_status` |
| `notes` |
| `created_at` |
| `updated_at` |

The CSV reader checks that the headers match exactly. It also stops safely with a clear error message if the file is empty, a row has the wrong number of columns, or a numeric value is invalid.

---

## Lookup Values

### Identifier Types

| ID | Value |
|---|---|
| 1 | Badge |
| 2 | Passport |
| 3 | Visa |

### Roles

| ID | Value |
|---|---|
| 1 | Admin |
| 2 | Field |
| 3 | Rift |
| 4 | Trainer |
| 5 | Astral |

### Employment Status

| ID | Value |
|---|---|
| 1 | Active |
| 2 | OnLeave |
| 3 | Terminated |

### Clearance Levels

| ID | Value |
|---|---|
| 1 | Alpha |
| 2 | Omega |
| 3 | Eclipse |

### Certification Status

| ID | Value |
|---|---|
| 1 | Active |
| 2 | Expired |
| 3 | Revoked |

The CLI accepts either the numeric lookup id or the display name for these prompts.

Examples:

- `1` or `Badge`
- `4` or `Trainer`
- `1` or `Active`

---

## Validation Rules

The CLI validates input before printing a simulated request.

Examples:

- required fields cannot be blank
- email must have a valid basic format
- email must stay unique
- `identifier_type_id + identifier_value` must stay unique
- dates must match `YYYY-MM-DD`
- `end_date` cannot be earlier than `start_date`
- `warden_id` must exist for update and certification actions
- `certification_id` must exist for certification update/removal actions

The program also handles closed or missing console input safely, so it does not dump a raw exception to the screen.

---

## How to Run

### Prerequisites

- Java 8 installed
- Windows PowerShell or Command Prompt

### Build

```bat
gradlew.bat build
```

### Run

```bat
gradlew.bat run
```

`gradle.properties` sets Gradle to plain console mode so the animated progress bar does not break the menu display while the program is running.

---

## How to Test

### Test 1: View All Wardens

1. Run `gradlew.bat run`
2. Enter `2`
3. Enter `1`

Expected result:

- all Warden rows display in a table
- full values display directly from the CSV snapshot without truncating database fields
- lookup reference text appears below the table

### Test 2: View Warden by ID

1. Enter `2`
2. Enter `2`
3. Enter `1001`

Expected result:

- one Warden row displays
- certifications for that Warden display underneath

### Test 3: Filter by Employment Status

Use either:

- `2` then `3` then `2`
- `2` then `3` then `OnLeave`

Expected result:

- only matching Warden rows display

### Test 4: Filter by Role

Use either:

- `2` then `4` then `4`
- `2` then `4` then `Trainer`

Expected result:

- only matching role rows display

### Test 5: Add New Warden

Sample input:

```text
1
Lyra
Vale
Badge
BG-9001
lyra.vale@neonark.org
Trainer
Active
Alpha
2026-04-21

```

Expected result:

- a simulated `POST /api/wardens` request is printed
- a JSON payload is shown
- the result says the backend would create a new Warden

### Test 6: Validation Checks

Try:

- duplicate identifier: `Badge` + `B-1001`
- duplicate email: `lyra.voss@neonark.org`
- invalid date order: `start_date = 2026-04-21`, `end_date = 2026-01-01`

Expected result:

- the CLI blocks the invalid value
- the prompt appears again until the input is corrected

### Test 7: Update Flow

Example:

```text
3
1
1001
Trainer
```

Expected result:

- a simulated `PUT` request is printed for the update

### Test 8: Certification Flow

Example:

```text
4
1
1001
Phase Anchor
2026-01-01
2027-01-01
Active
Renewed after advanced drill
```

Expected result:

- a simulated `POST` request is printed for the certification

### Test 9: Deactivate / Terminate Flow

Deactivate example:

```text
5
1
1001
```

Terminate example:

```text
5
2
1006
2026-04-21
```

Expected result:

- the CLI prints the correct simulated request and payload

---

## Important Note

The CSV files are treated as read-only snapshots.

That means:

- view actions read from CSV
- create/update/remove-style actions are simulated only
- the CSV files are never rewritten by the program

So if you add a Warden and then run `View All Wardens`, the new Warden will not appear in the CSV table. That is expected for this project.

---

## Submission Notes

- Submit the source project, not generated build output.
- The generated `build/` folder and `.gradle/` folder are excluded by `.gitignore`.
- The committed files that matter for grading are the Java source, CSV snapshot data, Gradle wrapper, and project configuration files.

---

## Summary

- The project follows the Project 3 Warden structure for fields and lookups.
- The CSV files are read-only and checked defensively.
- The menu, service, gateway, and request builder are separated into different parts.
- The program prints realistic simulated backend requests without needing a real server.
- The CLI now exits safely if console input ends unexpectedly.
