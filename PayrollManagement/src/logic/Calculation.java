package logic;

import java.util.*;

public class Calculation implements EmployeeDataInterface{

    private EmployeeDataInterface dataSource;
    private int ID;
    private Employee foundEmployee;
    private final int CONVERTION = 1390;
    String currentMonth = CurrentMonth.getCurrentMonth();

    public Calculation(EmployeeDataInterface dataSource, int ID){
        this.dataSource = dataSource;
        this.ID = ID;
        foundEmployee = findEmployee(this.ID);
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        return dataSource.getEmployeeInfo(currentMonth);
    }

    public Employee findEmployee(int ID){
        Employee emp = ((EmployeeManagement)dataSource).employeeCache.get(ID);
        if (emp != null) {
            System.out.println("Employee found by ID: " + ID);
            return emp;
        } else {
            System.err.println("No employee found!");
            return null;
        }
    }


    public Employee payrollCurrencyExchange(int ID, String newValue){
        Employee emp = findEmployee(ID);
        if(newValue.equalsIgnoreCase("USD")){
            convertToUSD(emp);
            return emp;
        }
        else if(newValue.equalsIgnoreCase("IQD")){
            convertToIQD(emp);
            return emp;
        }
        return emp;
    }

    public void convertToUSD(Employee emp){
        String currentCurrency = emp.getPayrollCurrency();
        if(currentCurrency == null || !currentCurrency.equals("USD")){
            emp.setBasicSalary(emp.getBasicSalary()/CONVERTION);
            emp.setAllowance(emp.getAllowance()/CONVERTION);
            emp.setAbsencePenalty(emp.getAbsencePenalty()/CONVERTION);
            emp.setInsurance(emp.getInsurance()/CONVERTION);
            emp.setIncomeTax(emp.getIncomeTax()/CONVERTION);
            emp.setGrossSalary(emp.getGrossSalary()/CONVERTION);
            emp.setTotalDeduction(emp.getTotalDeduction()/CONVERTION);
            emp.setTotalSalary(emp.getTotalSalary()/CONVERTION);
            emp.setNetIncome(emp.getNetIncome()/CONVERTION);
            emp.setPayrollCurrency("USD");
            System.out.println("Employee " + emp.getID() + " converted to USD.");
        }
        else{
            System.out.println("Already in USD.");
        }
    }

    public void convertToIQD(Employee emp){
    String currentCurrency = emp.getPayrollCurrency();
        if(currentCurrency == null || !currentCurrency.equals("IQD")){
            emp.setBasicSalary(emp.getBasicSalary()*CONVERTION);
            emp.setAllowance(emp.getAllowance()*CONVERTION);
            emp.setAbsencePenalty(emp.getAbsencePenalty()*CONVERTION);
            emp.setInsurance(emp.getInsurance()*CONVERTION);
            emp.setIncomeTax(emp.getIncomeTax()*CONVERTION);
            emp.setGrossSalary(emp.getGrossSalary()*CONVERTION);
            emp.setTotalDeduction(emp.getTotalDeduction()*CONVERTION);
            emp.setTotalSalary(emp.getTotalSalary()*CONVERTION);
            emp.setNetIncome(emp.getNetIncome()*CONVERTION);
            emp.setPayrollCurrency("IQD");
            System.out.println("Employee " + emp.getID() + " converted to IQD.");
        }
        else{
            System.out.println("Already in IQD.");
        }
    }

    public void calculateEmployee(){
        if(foundEmployee != null){
            calculateAll(foundEmployee);
        }
        else{
            System.out.println("Calculation failed, employee not found!");
        }
    }

    public Employee absenceDaysCalculationHandler(int ID, String newValue){
        Employee emp = findEmployee(ID);
        System.out.println("initializing changes to absence days");
        switch (newValue) {
            case "Add Absence":
                emp.setAbsenceDays(emp.getAbsenceDays() + 1);
                calculateEmployee();
                System.out.println("changes made");
                break;
            case "Remove Absence":
                emp.setAbsenceDays(emp.getAbsenceDays() - 1);
                calculateEmployee();
                System.out.println("changes made");
                break;
            default:
                System.out.println("Invalid Choice!");
                System.out.println("NO changes made");
                break;
        }

        return emp;
    }

    public Employee basicSalaryCalculationHandler(int ID, String newValue){
        double newSalary = Double.valueOf(newValue);
        Employee emp = findEmployee(ID);
        emp.setBasicSalary(newSalary);
        calculateEmployee();
        return emp;
    }

    public Employee allowanceCalculationHandler(int ID, String newValue){
        double newAllowance = Double.valueOf(newValue);
        Employee emp = findEmployee(ID);
        emp.setAllowance(newAllowance);
        calculateAll(emp);
        return emp;
    }

    public void calculateAll(Employee emp){
        double insurance = calculateInsurance(emp);
        double incomeTax = calculateIncomeTax(emp);
        double absencePenalty = calculateAbsencePenalty(emp);
        double totalDeduction = calculateTotalDeduction(emp);
        double grossSalary = calculateGrossSalary(emp);
        double totalSalary = calculateTotalEmployeeSalary(emp);
        double netIncome = calculateNetIncome(emp);
        emp.setInsurance(insurance);
        emp.setIncomeTax(incomeTax);
        emp.setAbsencePenalty(absencePenalty);
        emp.setTotalDeduction(totalDeduction);
        emp.setGrossSalary(grossSalary);
        emp.setTotalSalary(totalSalary);
        emp.setNetIncome(netIncome);
    }
    public double calculateInsurance(Employee emp){
        return emp.getBasicSalary() * 0.12;
    }

    public double calculateIncomeTax(Employee emp){
        return emp.getBasicSalary() * 0.05;
    }

    public double calculateAbsencePenalty(Employee emp){
        return (emp.getBasicSalary()/30) * emp.getAbsenceDays();
    }

    public double calculateTotalDeduction(Employee emp){
        return calculateIncomeTax(emp) + calculateInsurance(emp) + calculateAbsencePenalty(emp);
    }

    public double calculateGrossSalary(Employee emp){
        return emp.getBasicSalary() + emp.getAllowance();
    }

    public double calculateTotalEmployeeSalary(Employee emp){
        return calculateGrossSalary(emp) - calculateTotalDeduction(emp);
    }

    public double calculateNetIncome(Employee emp){
        return calculateTotalEmployeeSalary(emp);
    }
    
}
