-- Payroll Management database schema (SQLite).
--
-- The app runs this file on every start-up (DatabaseInitializer). Every statement
-- uses IF NOT EXISTS, so an existing payroll.db is left as it is. When the
-- database is brand new, the app also inserts the default login admin / admin123
-- (password stored as a SHA-256 hex digest, the same way the login screen hashes it).

-- Manager accounts used by the login screen.
CREATE TABLE IF NOT EXISTS manager_login (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL,
    password TEXT NOT NULL
);

-- One row per employee per payroll month (format yyyy-MM).
CREATE TABLE IF NOT EXISTS employee_info (
    id INTEGER,
    department TEXT,
    name_en TEXT,
    job_title TEXT,
    nationality TEXT,
    absence_days INTEGER,
    basic_salary REAL,
    allowance REAL,
    insurance REAL,
    income_tax REAL,
    absence_penalty REAL,
    gross_salary REAL,
    total_deduction REAL,
    total_employee_salary REAL,
    net_income REAL,
    payroll_currency TEXT,
    payroll_month TEXT,
    PRIMARY KEY (id, payroll_month)
);

-- History of every change made through the app.
CREATE TABLE IF NOT EXISTS audit_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT,
    action TEXT,
    table_name TEXT,
    row_id INTEGER,
    field TEXT,
    old_value TEXT,
    new_value TEXT,
    timestamp DATETIME
);
