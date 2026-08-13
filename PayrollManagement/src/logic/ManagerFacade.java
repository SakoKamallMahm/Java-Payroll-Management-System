package logic;

import java.io.IOException;
import java.sql.*;
import java.util.List;

public class ManagerFacade {

    private EmployeeManagement employeeManagement;
    private AuditLogging auditLogger;
    private DocumentGeneratorFactory docGenFactory;

    public ManagerFacade() {
        this.employeeManagement = new EmployeeManagement();
        this.auditLogger = AuditLogging.getInstance();
        this.docGenFactory = new DocumentGeneratorFactory(employeeManagement);
    }

    public boolean login(String username, String password) {
        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("select * from manager_login where username=? and password=?");
        ) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Login Success!");
                return true;
            } else {
                System.out.println("Username or password is wrong!");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Employee> displayEmployees() {
        Display display = new Display(employeeManagement);
        return display.getStructuredData();
    }

    public List<Employee> displayEmployeeByMonth(String syncedMonth){
        CalendarSync calendarSync = new CalendarSync(employeeManagement, syncedMonth);
        return calendarSync.syncDate();
    }

    public void editEmployee(int empID, String fieldType, String newValue) {
        employeeManagement.editEmployeeInfo(empID, fieldType, newValue);
    }

    public boolean backupDatabase() {
        return Backup.performBackup();
    }

    public boolean payrollRollover() {
        return employeeManagement.updatePayrollMonth();
    }

    public List<AuditLog> displayLogs() {
        return auditLogger.getAllLogs();
    }

    public List<AuditLog> displayLogByUser(String user){
        return auditLogger.getLogsByUser(user);
    }

    public List<AuditLog> displayLogByBetweenDates(String date1, String date2){
        return auditLogger.getLogsBetweenDates(date1, date2);
    }

    public List<AuditLog> displayLogByDate(String date){
        return auditLogger.getLogsByDate(date);
    }

    public List<AuditLog> displayLogByAction(String action){
        return auditLogger.getLogsByAction(action);
    }

    public List<AuditLog> displayLogByEmpID(int empId){
        return auditLogger.getLogsByEmployeeId(empId);
    }

    public boolean exportPayroll(String format) {
        DocGenerationInterface generator = docGenFactory.createDocumentGenerator(format);
        try {
            generator.generate();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void addEmployee(String newDepartmenet, String newNameENG, String newJobTitle, String newNationality, Double newBasicSalary, Double newAllowance){
        employeeManagement.addEmployee(newDepartmenet, newNameENG, newJobTitle, newNationality, newBasicSalary, newAllowance);
    }

    public void removeEmployee(int ID){
        employeeManagement.removeEmployee(ID);
    }

    public int getEmployeeCount(){
        return employeeManagement.getEmployeeCount();
    }

}
