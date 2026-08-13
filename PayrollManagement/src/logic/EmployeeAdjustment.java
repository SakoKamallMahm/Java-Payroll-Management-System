package logic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class EmployeeAdjustment implements EmployeeDataInterface{

    private EmployeeDataInterface datasource;
    private String currentMonth = CurrentMonth.getCurrentMonth();
    private int lastEmployeeID;

    public EmployeeAdjustment(EmployeeDataInterface datasource, int lastEmployeeID){
        this.datasource = datasource;
        this.lastEmployeeID = lastEmployeeID;
    }

    public List<Employee> getEmployeeInfo(String currentMonth){
        return datasource.getEmployeeInfo(currentMonth);
    }

    private int getNextEmployeeID() {
        try (Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT MAX(id) FROM employee_info")) {
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
            return 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public Employee addEmployee(String newDepartmenet, String newNameENG, String newJobTitle, String newNationality, Double newBasicSalary, Double newAllowance){
        try{
            Calculation calculate = new Calculation(datasource, lastEmployeeID);
            int newEmployeeID = getNextEmployeeID();
            exceptionHandler(newDepartmenet);
            exceptionHandler(newNameENG);
            exceptionHandler(newJobTitle);
            exceptionHandler(newNationality);
            int newAbsenceDays = 0;
            exceptionHandler(newBasicSalary);
            exceptionHandler(newAllowance);
            double newAbsencePenalty = 0;
            double newInsurance = 0;
            double newIncomeTax = 0;
            double newGrossSalary = 0;
            double newTotalDeduction = 0;
            double newTotalSalary = 0;
            double newNetIncome = 0;
            String newPayrollCurrency = "IQD";
            String newPayrollMonth = currentMonth;
            Employee emp = new Employee(
                newEmployeeID, 
                newDepartmenet, 
                newNameENG, 
                newJobTitle, 
                newNationality, 
                newAbsenceDays, 
                newBasicSalary, 
                newAllowance, 
                newAbsencePenalty, 
                newInsurance, 
                newIncomeTax, 
                newGrossSalary, 
                newTotalDeduction, 
                newTotalSalary, 
                newNetIncome, 
                newPayrollCurrency, 
                newPayrollMonth
            );
            calculate.calculateAll(emp);

            if(datasource instanceof EmployeeManagement){
                ((EmployeeManagement)datasource).employeeCache.put(newEmployeeID, emp);
            }

            System.out.println("Added new employee with ID: " + newEmployeeID);
            return emp;
        }
        catch(IllegalArgumentException e){
            e.printStackTrace();
            return null;
        }
    }

    public void employeeRemoval(Map<Integer, Employee> employeeCache, int ID){
        if(employeeCache.containsKey(ID)){
            employeeCache.remove(ID);
            System.out.println("Employee removed from cache.");
        }else {
            System.out.println("Employee not found in cache.");
            return;
        }
    }

    private void exceptionHandler(String text){
        if(text == null || text.isEmpty()){
            throw new IllegalArgumentException("This Field Cannot Be Empty!");
        }
    }

    private void exceptionHandler(double num){
        if(num < 0){
            throw  new IllegalArgumentException("Number Cannot Be Negative!");
        }
    }
}
