# UniAccounts — Design Patterns (Work 1 + Work 2)

Java student-account management project using the required design patterns.

## Requirements

- JDK 17 or newer
- XAMPP with MySQL/MariaDB running
- MySQL Connector/J JAR in `lib/`

## 1. Prepare the database (first setup only)

1. Start **Apache** and **MySQL** in the XAMPP Control Panel.
2. Open `http://localhost/phpmyadmin`.
3. Select the **Import** tab.
4. Import `database/database.sql`.
5. The script creates the `uniaccounts` database and the three tables:
   - `students`: student details and account status.
   - `student_courses`: courses belonging to each student.
   - `audit_log`: recorded account events.

If your MySQL `root` user has a password, update the username/password in
`src/uniaccounts/util/DatabaseConnection.java`. The default XAMPP configuration
often uses `root` with an empty password, which is what this project currently uses.

**Important:** Do not drop or re-import the database each time you run the program.
The database is persistent. The application no longer clears student records or
the audit log at startup.

## 2. Compile and run (Windows Command Prompt)

Run these commands from the project root. The wildcard includes the Connector/J JAR
in `lib`:

```bat
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src src/uniaccounts/Main.java src/uniaccounts/ValidationDemo.java
java -cp "out;lib/*" uniaccounts.Main
```

To run the validation demo:

```bat
java -cp "out;lib/*" uniaccounts.ValidationDemo
```

For macOS/Linux, use `:` instead of `;` in the runtime classpath:

```bash
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src src/uniaccounts/Main.java src/uniaccounts/ValidationDemo.java
java -cp "out:lib/*" uniaccounts.Main
```

## 3. Verify saved data

In phpMyAdmin, select the `uniaccounts` database and run:

```sql
SELECT * FROM students;
SELECT * FROM student_courses;
SELECT * FROM audit_log ORDER BY id;
```

Close the Java program and run it again. Previously stored records should remain.
The demonstration creates its three sample accounts only when their IDs do not
already exist. Legacy import may report duplicates on later runs; it will not
replace existing records.

## 4. Patterns used

| Work | Pattern | Main class(es) | Purpose |
|---|---|---|---|
| 1 | Builder | `StudentAccount.Builder` | Builds a validated account with mandatory and optional fields |
| 1 | Singleton | `AccountRepository`, `AuditLogger`, `DatabaseConnection` | Shares the repository, audit logger and database connection |
| 1 | Prototype | `StudentAccount.cloneFor()` | Copies a template and gives the copy a new identity |
| 2 | State | `AccountState`, `PendingState`, `ActiveState`, `SuspendedState`, `ClosedState` | Changes account behaviour according to its lifecycle state |
| 2 | Observer | `AccountEventManager`, `AuditObserver`, `EmailNotifier`, `AdminDashboard` | Notifies several listeners when an account event occurs |
| 2 | Strategy | `ExportStrategy`, `CsvExport`, `JsonExport` | Exports accounts in CSV or JSON |
| 2 | Composite | `UniversityComponent`, `UniversityNode`, `AccountLeaf` | Represents the university hierarchy and counts accounts |
| 2 | Adapter | `AccountSource`, `LegacyAccountAdapter` | Converts records from the legacy system to `StudentAccount` |
| 2 | Decorator | `StudentService`, `BasicService`, service decorators | Adds optional student services in combinations |
| 2 | Facade | `UniAccountsFacade` | Provides one simplified entry point to the system |

## 5. Project structure

```text
database/database.sql
lib/mysql-connector-j-26.10.0.jar
src/uniaccounts/
  adapter/
  composite/
  decorator/
  facade/
  legacy/
  model/
  observer/
  repository/
  state/
  strategy/
  util/
  Main.java
  ValidationDemo.java
docs/
```

## Notes

- `students` and `student_courses` are persistent MySQL data.
- `audit_log` is also stored in MySQL and remains after program exit.
- `AdminDashboard` counts events observed during the current Java run; its in-memory
  counters reset when the application is restarted. The permanent audit history is
  available in the `audit_log` table.
- `Main` is a demonstration program. It reuses existing sample accounts instead of
  inserting duplicate IDs every time it is launched.
