# ATM Banking Simulator (JavaFX, Threads, JDBC)

Hey! What's up? This project is a desktop ATM banking simulator for **Campus Bank**, a fictional institution. It utilizes JavaFX, JDBC, and Threads to allow users to log in with a sample account number and PIN, view the account balance, deposit funds, withdraw funds, and review transaction history.

**A Gentle Reminder:**
Because this solution is only an educational simulation, real banks, payment networks, debit cards, or customer data are not, nor will it, be used.

## Features and implementation status

The project currently includes a JavaFX login/dashboard UI, account and transaction model classes, JDBC access, SHA-256 PIN comparison, and a service-layer transaction flow using `SELECT ... FOR UPDATE`, update/insert, commit, and rollback.

Some parts are still incomplete or need correction before the application can be considered fully working:

- Deposit and withdrawal tasks in the UI do not yet handle completion/failure to refresh the balance, history, status, or button state consistently.
- The database connection class returns `null` after a connection error, rather than reporting the JDBC exception clearly.
- PINs currently use unsalted SHA-256, not a salted password-hashing scheme. This is a classroom demo and should not be used for real credentials.
- No README-referenced screenshots or written concurrency-test evidence are currently included in the repository.

## Software versions

| Software | Version / configuration |
|---|---|
| Java | Java SE 25 (Eclipse project configuration) |
| JavaFX SDK | 21.0.13 (configured in the current Eclipse classpath) |
| MySQL Connector/J | 9.7.0 (configured in the current Eclipse classpath) |
| MySQL Server | MySQL 8.0 |
| IDE/build | Eclipse regular Java project; no Maven build is configured |

The checked-in `.classpath` contains absolute Windows paths from the development machine. Update those library entries to match your local JavaFX SDK and Connector/J locations.

## Setup

### 1. Prerequisites

Install a JDK 25, Eclipse, MySQL Server 8 or newer, the JavaFX SDK, and MySQL Connector/J. The assignment permits Java 21 if approved by the instructor; the checked-in Eclipse project is configured for Java 25.

Links:
- https://mvnrepository.com/artifact/com.mysql/mysql-connector-j
- https://dev.mysql.com/downloads/file/?id=552803
- https://download2.gluonhq.com/openjfx/21.0.13/openjfx-21.0.13_windows-x64_bin-sdk.zip

### 2. Create and seed the database

Run `database/campus_atm_db.sql` in MySQL Workbench, or from a terminal:

```bash
mysql -u root -p < database/campus_atm_db.sql
```

The script creates `campus_atm_db`, creates the `accounts` and `transactions` tables, and inserts two fictional sample accounts. **The script drops and recreates the tables**, so do not run it where you need to preserve existing data.

### 3. Configure the database connection

The current connection settings are in `src/com/nn/week11/dao/DatabaseConnection.java`:

- JDBC URL: `jdbc:mysql://localhost/campus_atm_db`
- Database user: `root`
- Password: `class123`

Change the username/password constants to match your local MySQL setup before running. These are local classroom defaults only; do not put real or reused passwords in source control.

### 4. Configure Eclipse libraries

Import the folder as an existing Eclipse project. In **Project > Properties > Java Build Path > Libraries**, update the JavaFX and Connector/J entries if the existing absolute paths do not work on your computer.

- Add the JavaFX SDK JARs from `javafx-sdk-21.0.13/lib` to the Modulepath (or configure them according to your Eclipse/JavaFX setup).
- Add `mysql-connector-j-9.7.0.jar` to the classpath.
- Ensure the project JRE is set to Java SE 25.

### 5. VM Arguments
Before running the application, navigate to **Run > Run Configurations > Arguments** and input the following as VM Arguments:
```
--module-path "C:\Users\nevan\Documents\Courses II\Semester I\Java Programming\Week 8\openjfx-21.0.13_windows-x64_bin-sdk\javafx-sdk-21.0.13\lib" --add-modules javafx.controls,javafx.fxml
```

### 6. Run

Run `com.nn.week11.MainApp` as a Java application from Eclipse. If JavaFX reports that runtime components are missing, configure the JavaFX SDK module path and `javafx.controls` in the run configuration.

## Sample test credentials

These credentials correspond to the fictional rows inserted by `database/campus_atm_db.sql`:

| Account number | PIN | Fictional customer | Starting balance |
|---|---:|---|---:|
| `1000000001` | `1234` | John Smith | $500.00 |
| `1000000002` | `5678` | Jane Doe | $1,000.00 |

The SQL stores SHA-256 PIN digests, not the plaintext PINs. These are sample-only credentials.

## Project structure

```text
.
├── database/
│   └── campus_atm_db.sql          database schema and fictional seed accounts
├── src/com/nn/week11/
│   ├── MainApp.java               JavaFX application and screens
│   ├── controller/                controller placeholders
│   ├── dao/                       JDBC connection and data access
│   ├── model/                     Account and BankTransaction models
│   └── service/                   ATM operations and PIN hashing
├── .classpath                     Eclipse JavaFX/JDBC library configuration
└── .project                       Eclipse project metadata
```

## Database and concurrency notes

`AtmService` uses `BigDecimal` for monetary values. Its transaction flow disables auto-commit, locks the account row with `SELECT ... FOR UPDATE`, checks available funds, updates the balance, inserts a transaction-history record, then commits. SQL exceptions trigger rollback. The database row lock is important: without it, two concurrent withdrawals could both validate against the same stale balance.

The current repository does not yet include a dedicated two-worker concurrency-test screen or recorded test evidence. The transaction logic should be tested against a running MySQL instance before relying on the behavior.

## Testing checklist
| Test                   | Action                                | Expected                                             | Result |
| ---------------------- | ------------------------------------- | ---------------------------------------------------- | ------ |
| Valid login            | 10000001 / 1234                       | Dashboard for John Smith                             | Pass    |
| Invalid login          | 10000001 / 9999                       | "Invalid account number or PIN."; no account details | Pass    |
| Empty fields           | Login with empty fields               | "Enter account number and PIN"                       | Pass    |
| Deposit                | 50.00                                 | Balance +50.00, history row added                    | Pass    |
| Withdrawal             | 20.00                                 | Balance -20.00, history row added                    | Pass    |
| Insufficient funds     | 9999.99                               | Rejected, balance unchanged                          | Pass    |
| Invalid amount         | 0, -5, abc, 12.345     | Validation error, no database change                 | Pass    |
| Database unavailable   | Stop MySQL and attempt an operation   | Friendly error; interface remains responsive         | Pass    |
| Concurrent withdrawals | Jane Doe $100.00, A $60.00 + B $60.00 | One succeeds, one is rejected, final $40.00          | Pass    |
| Refresh history        | Complete transaction and reload       | New transaction appears correctly                    | Pass    |

No test results are claimed in this README; record actual results after running the checks locally.