package logic;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EmployeeManagement implements EmployeeDataInterface{

    private AuditLogging logger = AuditLogging.getInstance();
    private String currentMonth = CurrentMonth.getCurrentMonth();
    private int employeeCount = 0;
    Map<Integer, Employee> employeeCache = new HashMap<>();

    public int getEmployeeCount(){
        return employeeCount;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        List<Employee> employees = new ArrayList<>();
        employeeCount = 0;
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM employee_info WHERE payroll_month = ?")
        )
        {
            stmt.setString(1, payrollMonth);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                Employee emp = new Employee(
                    rs.getInt("id"),
                    rs.getString("department"),
                    rs.getString("name_en"),
                    rs.getString("job_title"),
                    rs.getString("nationality"),
                    rs.getInt("absence_days"),
                    rs.getDouble("basic_salary"),
                    rs.getDouble("allowance"),
                    rs.getDouble("absence_penalty"),
                    rs.getDouble("insurance"),
                    rs.getDouble("income_tax"),
                    rs.getDouble("gross_salary"),
                    rs.getDouble("total_deduction"),
                    rs.getDouble("total_employee_salary"),
                    rs.getDouble("net_income"),
                    rs.getString("payroll_currency"),
                    rs.getString("payroll_month")
                );
                employees.add(emp);
                employeeCache.put(emp.getID(), emp);
                employeeCount++;
            }
        }
        catch(SQLException e){
            System.err.println("Database Connection Failed, Employees Are Not Imported!");
            e.printStackTrace();
        }
        return employees;
    }

    public void editEmployeeInfo(int ID, String fieldType, String newValue){
        Calculation calculate = new Calculation(this, ID);
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM employee_info WHERE id = ? AND payroll_month = ?");
        )
        {
            stmt.setInt(1, ID);
            stmt.setString(2, currentMonth);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                switch (fieldType) {
                    case "Department":
                        String oldDepartment = rs.getString("department");
                        updateEmployeeInfo(con, "department", newValue, ID);
                        logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Department", oldDepartment, newValue);
                        break;
                    case "Name (ENG)":
                        String oldNameENG = rs.getString("name_en");
                        updateEmployeeInfo(con, "name_en", newValue, ID);
                        logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Name (ENG)", oldNameENG, newValue);
                        break;
                    case "Job Title":
                        String oldJobTitle = rs.getString("job_title");
                        updateEmployeeInfo(con, "job_title", newValue, ID);
                        logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Job Title", oldJobTitle, newValue);
                        break;
                    case "Nationality":
                        String oldNationality = rs.getString("nationality");
                        updateEmployeeInfo(con, "nationality", newValue, ID);
                        logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Nationality", oldNationality, newValue);
                        break;
                    case "Absence Days":
                        System.out.println("Making Changes to absence days");
                        String oldAbsenceDays = rs.getString("absence_days");
                        updateEmployeeCalculationInDB(con, 
                        calculate.absenceDaysCalculationHandler(ID, newValue));
                        try
                        (
                            PreparedStatement refresh = con.prepareStatement("SELECT absence_days FROM employee_info WHERE id = ? AND payroll_month = ?")
                        )
                        {
                            refresh.setInt(1, ID);
                            refresh.setString(2, currentMonth);
                            ResultSet newRs = refresh.executeQuery();
                            if (newRs.next()) {
                                    String newAbsenceDays = newRs.getString("absence_days");
                                logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Absence Days", oldAbsenceDays, newAbsenceDays);
                            }
                        }
                        catch(SQLException e){
                            System.err.println("Error occured while logging changes to absence days!");
                            e.printStackTrace();
                        }
                        break;
                    case "Basic Salary":
                        String oldBasicSalary = rs.getString("basic_salary");
                        updateEmployeeCalculationInDB(con, 
                        calculate.basicSalaryCalculationHandler(ID, newValue));
                        try
                        (
                            PreparedStatement refresh = con.prepareStatement("SELECT basic_salary FROM employee_info WHERE id = ? AND payroll_month = ?")
                        )
                        {
                            refresh.setInt(1, ID);
                            refresh.setString(2, currentMonth);
                            ResultSet newRs = refresh.executeQuery();
                            if (newRs.next()) {
                                String newBasicSalary = newRs.getString("basic_salary");     
                                logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Basic Salary", oldBasicSalary, newBasicSalary);
                            }
                        }
                        catch(SQLException e){
                            System.err.println("Error occured while logging changes to basic salary!");
                            e.printStackTrace();
                        }
                        break;
                    case "Allowance":
                        String oldAllowance = rs.getString("allowance");
                        updateEmployeeCalculationInDB(con, 
                        calculate.allowanceCalculationHandler(ID, newValue));
                        try
                        (
                            PreparedStatement refresh = con.prepareStatement("SELECT allowance FROM employee_info WHERE id = ? AND payroll_month = ?")
                        )
                            {
                            refresh.setInt(1, ID);
                            refresh.setString(2, currentMonth);
                            ResultSet newRs = refresh.executeQuery();
                            if (newRs.next()) {
                                String newAllowanceDB = newRs.getString("allowance");     
                                logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Allowance", oldAllowance, newAllowanceDB);
                            }
                        }
                        catch(SQLException e){
                            System.err.println("Error occured while logging changes to allowance!");
                            e.printStackTrace();
                        }
                        break;
                    case "Payroll Currency":
                        String oldPayrollCurrency = rs.getString("payroll_currency");
                        updateEmployeeCalculationInDB(con, 
                        calculate.payrollCurrencyExchange(ID, newValue));
                        
                        try
                        (
                            PreparedStatement refresh = con.prepareStatement("SELECT payroll_currency FROM employee_info WHERE id = ? AND payroll_month = ?")
                        )
                        {
                            refresh.setInt(1, ID);
                            refresh.setString(2, currentMonth);
                            ResultSet newRs = refresh.executeQuery();
                            if (newRs.next()) {
                                String newPayrollCurrency = newRs.getString("payroll_currency");     
                                logger.logChanges(con, "Admin", "Log Change", "employee_info", ID, "Payroll Currency", oldPayrollCurrency, newPayrollCurrency);
                            }
                        }
                        catch(SQLException e){
                            System.err.println("Error occured while logging changes to payroll currency!");
                            e.printStackTrace();
                        }
                        break;
                    default:
                        System.out.println("Invalid Input!");
                        break;
                }
            }
        }
        catch(SQLException e){
            System.err.println("Employee Editing Failed, Could Not Get Connection To Database!");
            e.printStackTrace();
        }
    }

    public void addEmployee(String newDepartmenet, String newNameENG, String newJobTitle, String newNationality, Double newBasicSalary, Double newAllowance){
        EmployeeAdjustment empAjd = new EmployeeAdjustment(this, employeeCount);
        Employee newEmp = empAjd.addEmployee(newDepartmenet, newNameENG, newJobTitle, newNationality, newBasicSalary, newAllowance);
                if (newEmp != null) {
                    employeeCache.put(newEmp.getID(), newEmp);
                    employeeCount = Math.max(employeeCount, newEmp.getID());
                    System.out.println("Employee added with ID: " + newEmp.getID());
                    try
                    (
                        Connection con = DatabaseConnection.getConnection();
                    )
                    {
                        logger.logChanges(con, "Admin", "Add Employee", "employee_info", newEmp.getID(), "Employee Addition", "Null", "New Employee Details");
                    }
                    catch(SQLException e){
                        e.printStackTrace();
                    }
                }
                else{
                    System.err.println("Failed to add employee!");
                }
                System.out.println("Inserting into Database...");
                insertEmployeeToDB(newEmp);
    }

    public void removeEmployee(int ID){
        EmployeeAdjustment empAdj = new EmployeeAdjustment(this, employeeCount);
        empAdj.employeeRemoval(employeeCache, ID);
        if(removeEmployeeFromDB(ID)){
            System.out.println("Employee Removed From DB");
            try
            (
                Connection con = DatabaseConnection.getConnection();
            )
            {
                logger.logChanges(con, "Admin", "Remove Employee", "employee_info", ID, "Employee Removal", "Employee Information", "Deleted");
            }
            catch(SQLException e){
                e.printStackTrace();
            }
        }
        else{
            System.err.println("Failed To Delete From DB");
        }
    }

    public void updateEmployeeInfo(Connection con, String column, Object value, int employeeID){
        try
        (
            PreparedStatement stmt = con.prepareStatement("UPDATE employee_info SET " + column + " = ? WHERE id = ? AND payroll_month = ?");
        )
        {
            stmt.setObject(1, value);
            stmt.setInt(2, employeeID);
            stmt.setString(3, currentMonth);
            int rows = stmt.executeUpdate();
            if(rows>0){
                System.out.println(column + " updated successfully to " + value);
            }
            else{
                System.out.println("No updates occured!");
            }
        }
        catch(SQLException e){
            System.err.println(column + " update failed, " + value + " was not assigned to employee with ID: " + employeeID);
            e.printStackTrace();
        }
    }

    public void updateEmployeeCalculationInDB(Connection con, Employee emp){
        String SQL = "UPDATE employee_info SET " +
            "absence_days = ?, basic_salary = ?, allowance = ?, " +
            "insurance = ?, income_tax = ?, absence_penalty = ?, total_deduction = ?, " +
            "gross_salary = ?, total_employee_salary = ?, net_income = ?, payroll_currency = ? " +
            "WHERE id = ? AND payroll_month = ?";

        try
        (
            PreparedStatement stmt = con.prepareStatement(SQL);
        )
        {
            stmt.setInt(1, emp.getAbsenceDays());
            stmt.setDouble(2, emp.getBasicSalary());
            stmt.setDouble(3, emp.getAllowance());
            stmt.setDouble(4, emp.getInsurance());
            stmt.setDouble(5, emp.getIncomeTax());
            stmt.setDouble(6, emp.getAbsencePenalty());
            stmt.setDouble(7, emp.getTotalDeduction());
            stmt.setDouble(8, emp.getGrossSalary());
            stmt.setDouble(9, emp.getTotalSalary());
            stmt.setDouble(10, emp.getNetIncome());
            stmt.setString(11, emp.getPayrollCurrency());
            stmt.setInt(12, emp.getID());
            stmt.setString(13, currentMonth);


            int rows = stmt.executeUpdate();
            if(rows > 0){
                System.out.println("Employee ID " + emp.getID() + " updated successfully.");
            }
            else{
                System.err.println("Employee ID " + emp.getID() + " not found in database.");
            }
        }
        catch(SQLException e){
            System.err.println("An error occured with updating Employee Information after Calculation");
            e.printStackTrace();
        }
    }

    public boolean updatePayrollMonth(){
        try
        (
            Connection con = DatabaseConnection.getConnection();
        )
        {
            if(!checkPayrollMonth(con)){
                updatePayrollMonth(con);
                System.out.println("Update was Successful!");
                Backup.performBackup();
                con.close();
                return true;
            }
            else{
                System.out.println("Payroll month already exists!");
                con.close();
                return false;
            }
        }
        catch(SQLException e){
            System.err.println("Connection To Database Failed!");
            e.printStackTrace();
            return false;
        }
    }

    public boolean checkPayrollMonth(Connection con){
        try
        (
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM employee_info WHERE payroll_month = ?");
        )
        {
            stmt.setString(1, currentMonth);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                System.out.println("Payroll Month Exists!");
                return true;
            }
            else{
                System.out.println("Payroll Month does not exist!");
                return false;
            }
        }
        catch(SQLException e){
            System.err.println("Connection To Database Failed!");
            e.printStackTrace();
            return false;
        }
    }

    public void updatePayrollMonth(Connection con){
        String previousMonth = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        PreparedStatement stmt = null;

        try {
            con.setAutoCommit(false);

            stmt = con.prepareStatement(
                "INSERT INTO employee_info (id, department, name_en, job_title, nationality, absence_days, basic_salary, allowance, payroll_month) " +
                "SELECT id, department, name_en, job_title, nationality, 0, basic_salary, allowance, ? " +
                "FROM employee_info WHERE payroll_month = ?"
            );

            stmt.setString(1, currentMonth);
            stmt.setString(2, previousMonth);
            stmt.executeUpdate();
            logger.logChanges(con, "Admin", "Update", "employee_info", 0, "Payroll Rollover", "null", "null");
            con.commit();
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null){
                    stmt.close();
                }
                con.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public boolean insertEmployeeToDB(Employee emp) {
        System.out.println("initializing database insertion");
        String insertSql = "INSERT INTO employee_info "
            + "(id, department, name_en, job_title, nationality, absence_days, basic_salary, allowance, "
            + "absence_penalty, insurance, income_tax, gross_salary, total_deduction, total_employee_salary, net_income, "
            + "payroll_currency, payroll_month) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(insertSql)) {
            System.out.println("Connected to database");
            ps.setInt(1, emp.getID());
            ps.setString(2, emp.getDepartment());
            ps.setString(3, emp.getNameENG());
            ps.setString(4, emp.getJobTitle());
            ps.setString(5, emp.getNationality());
            ps.setInt(6, emp.getAbsenceDays());
            ps.setDouble(7, emp.getBasicSalary());
            ps.setDouble(8, emp.getAllowance());
            ps.setDouble(9, emp.getAbsencePenalty());
            ps.setDouble(10, emp.getInsurance());
            ps.setDouble(11, emp.getIncomeTax());
            ps.setDouble(12, emp.getGrossSalary());
            ps.setDouble(13, emp.getTotalDeduction());
            ps.setDouble(14, emp.getTotalSalary());
            ps.setDouble(15, emp.getNetIncome());
            ps.setString(16, emp.getPayrollCurrency());
            ps.setString(17, emp.getPayrollMonth());
            
            System.out.println("inserting");
            int rows = ps.executeUpdate();
            System.out.println("inserted");
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Failed to add into database!");
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeEmployeeFromDB(int ID){
        try (Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("DELETE FROM employee_info WHERE id = ? AND payroll_month = ?")) {
            
            stmt.setInt(1, ID);
            stmt.setString(2, currentMonth);

            int rowsDeleted = stmt.executeUpdate();

            if(rowsDeleted > 0) {
                System.out.println("Employee removed from database.");
                return true;
            } else {
                System.out.println("Employee not found in database.");
                return false;
            }
        } catch(SQLException e) {
            System.err.println("Error removing employee from database.");
            e.printStackTrace();
            return false;
        }
    }
    
}