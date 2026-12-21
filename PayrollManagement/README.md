# Penjwen Group Payroll

A desktop payroll app built with JavaFX and SQLite. You can manage employees, record
absences, roll payroll over to a new month, export payroll to PDF or Excel, back up
the database, and browse an audit log of every change.

## Requirements

- Windows
- JDK 24 or newer (`java -version` should print 24+)
- Everything else (JavaFX, SQLite JDBC, Apache POI, PDFBox, Log4j) is already in `lib/`

## Running the app

All commands run from this `PayrollManagement` folder. The app looks for its
database relative to the current folder.

### Option 1: packaged jar

The jar is not stored in git.

1. Download `PayrollManagement.jar` from the repository's
   [Releases page](https://github.com/SakoKamallMahm/Java-Payroll-Management-System/releases).
2. Put it in this `PayrollManagement` folder, next to `PenjwenGroup.bat`.
3. Double-click `PenjwenGroup.bat`, or run it from a terminal.

### Option 2: build and run from source (PowerShell)

```powershell
$env:PATH = "$PWD\lib;$env:PATH"
javac -encoding UTF-8 -d bin -cp "lib/*" (Get-ChildItem src -Recurse -Filter *.java).FullName
Copy-Item src\view\*.fxml bin\view\
Copy-Item src\resources bin -Recurse -Force
java --module-path lib --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp "bin;lib/*" view.MainApp
```

## First launch: the database is created automatically

The database is not stored in git. On first launch, if
`src/resources/Database/payroll.db` does not exist, the app:

1. creates the `src/resources/Database` and `src/resources/Backup` folders,
2. creates the tables `manager_login`, `employee_info` and `audit_log` from
   [`src/resources/Database/schema.sql`](src/resources/Database/schema.sql),
3. adds one login account.

Every table is created with `CREATE TABLE IF NOT EXISTS`, so an existing database is
never changed.

### Default login

| Username | Password   |
|----------|------------|
| `admin`  | `admin123` |

> **Change this password after your first login.** Everyone who reads this README
> knows the default password.

The app has no screen for changing the password yet, so change it directly in the
database. Passwords are stored as SHA-256 hex digests.

1. Get the hash of your new password (PowerShell):

   ```powershell
   $p = 'YourNewPassword'
   -join ([Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($p)) | ForEach-Object { $_.ToString('x2') })
   ```

2. Open `src/resources/Database/payroll.db` in a SQLite tool, such as
   [DB Browser for SQLite](https://sqlitebrowser.org/), and run:

   ```sql
   UPDATE manager_login SET password = '<hash from step 1>' WHERE username = 'admin';
   ```

## Sample data (optional)

A new database has no employees. To try the app with demo data, load 20 made-up
employees with salaries in IQD for the current payroll month:

- From the packaged jar (downloaded as in Option 1): `java -cp PayrollManagement.jar logic.SampleData`
- From source, after building: `java -cp "bin;lib/*" logic.SampleData`
- In VS Code: run the **Load sample data** launch configuration
- In any SQLite tool: run [`src/resources/Database/seed-data.sql`](src/resources/Database/seed-data.sql)

The sample data only loads into an empty `employee_info` table. If the database
already has employees, nothing is added. The app never loads sample data on its own.

## Folder structure

| Path | Contents |
|------|----------|
| `src/logic` | Payroll logic, database access, exports, audit log |
| `src/view` | JavaFX screens (`.fxml`) and their controllers |
| `src/resources/Images` | Icons and the company letterhead |
| `src/resources/Database` | `schema.sql`, `seed-data.sql` and your local `payroll.db` (not in git) |
| `src/resources/Backup` | `payroll-backup.db`, written by the Backup button (not in git) |
| `lib` | Third-party jars and the JavaFX native libraries |
| `bin` | Compiled output (not in git) |
| `PayrollManagement.jar` | Packaged app, downloaded from Releases (not in git) |
| `PenjwenGroup.bat` | Starts `PayrollManagement.jar` |
