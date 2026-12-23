-- Optional demo data: 20 made-up employees with salaries in IQD.
-- All names are fictional.
--
-- Rows are added for the current payroll month, so they show on the main screen
-- straight away. Derived columns use the same formulas as logic/Calculation.java:
--   insurance = 12% of basic, income tax = 5% of basic,
--   absence penalty = basic / 30 * absence days,
--   gross = basic + allowance, net = gross - (insurance + tax + penalty).
--
-- Safety: this inserts nothing if employee_info already has any row.
-- Load it with:  java -cp PayrollManagement.jar logic.SampleData
-- or run this file in any SQLite tool against src/resources/Database/payroll.db.

WITH sample (id, department, name_en, job_title, nationality, absence_days, basic_salary, allowance) AS (
    VALUES
        ( 1, 'Finance',          'Karwan Omar Aziz',        'Senior Accountant',               'Iraqi', 0, 1450000, 200000),
        ( 2, 'Finance',          'Zainab Hassan Ali',       'Payroll Specialist',              'Iraqi', 1, 1100000, 150000),
        ( 3, 'IT',               'Rebwar Jalal Salih',      'Software Engineer',               'Iraqi', 0, 1800000, 250000),
        ( 4, 'IT',               'Shilan Kamal Rashid',     'Network Administrator',           'Iraqi', 0, 1350000, 200000),
        ( 5, 'HR',               'Dilan Sabir Mahmood',     'HR Manager',                      'Iraqi', 0, 1900000, 300000),
        ( 6, 'HR',               'Mustafa Abdullah Kadhim', 'HR Officer',                      'Iraqi', 2,  950000, 125000),
        ( 7, 'Marketing',        'Nazdar Faraj Ahmed',      'Marketing Coordinator',           'Iraqi', 0, 1050000, 150000),
        ( 8, 'Marketing',        'Hawre Anwar Qadir',       'Graphic Designer',                'Iraqi', 0, 1000000, 100000),
        ( 9, 'Operations',       'Soran Bakhtiyar Hama',    'Operations Manager',              'Iraqi', 0, 2400000, 350000),
        (10, 'Logistics',        'Omar Jabbar Hamid',       'Logistics Coordinator',           'Iraqi', 1, 1150000, 150000),
        (11, 'Logistics',        'Bawan Ismail Karim',      'Truck Driver',                    'Iraqi', 0,  800000, 150000),
        (12, 'Customer Service', 'Noor Sami Abbas',         'Customer Service Representative', 'Iraqi', 0,  750000, 100000),
        (13, 'Customer Service', 'Avan Hemin Rauf',         'Call Center Supervisor',          'Iraqi', 0, 1000000, 125000),
        (14, 'Engineering',      'Shvan Dler Mustafa',      'Civil Engineer',                  'Iraqi', 0, 2000000, 300000),
        (15, 'Engineering',      'Ali Raad Hussein',        'Mechanical Engineer',             'Iraqi', 0, 1850000, 250000),
        (16, 'Production',       'Sazan Hiwa Tahir',        'Production Supervisor',           'Iraqi', 0, 1300000, 200000),
        (17, 'Production',       'Diyar Nawzad Othman',     'Machine Operator',                'Iraqi', 3,  850000, 100000),
        (18, 'Quality Control',  'Lana Aras Jamal',         'Quality Inspector',               'Iraqi', 0, 1050000, 125000),
        (19, 'Maintenance',      'Haider Kareem Jasim',     'Maintenance Technician',          'Iraqi', 0,  900000, 150000),
        (20, 'Maintenance',      'Ara Shwan Latif',         'Electrician',                     'Iraqi', 0,  950000, 150000)
),
calc AS (
    SELECT *,
           basic_salary * 0.12                  AS insurance,
           basic_salary * 0.05                  AS income_tax,
           (basic_salary / 30.0) * absence_days AS absence_penalty,
           basic_salary + allowance             AS gross_salary
    FROM sample
)
INSERT INTO employee_info (
    id, department, name_en, job_title, nationality, absence_days, basic_salary, allowance,
    insurance, income_tax, absence_penalty, gross_salary, total_deduction,
    total_employee_salary, net_income, payroll_currency, payroll_month
)
SELECT id, department, name_en, job_title, nationality, absence_days, basic_salary, allowance,
       insurance, income_tax, absence_penalty, gross_salary,
       income_tax + insurance + absence_penalty,
       gross_salary - (income_tax + insurance + absence_penalty),
       gross_salary - (income_tax + insurance + absence_penalty),
       'IQD',
       strftime('%Y-%m', 'now', 'localtime')
FROM calc
WHERE NOT EXISTS (SELECT 1 FROM employee_info);
