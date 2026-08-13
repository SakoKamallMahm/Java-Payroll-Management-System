package logic;

public class Employee {
    private int ID;
    private String department;
    private String nameENG;
    private String jobTitle;
    private String nationality;
    private int absenceDays;
    private double basicSalary;
    private double allowance;
    private double absencePenalty;
    private double insurance;
    private double incomeTax;
    private double grossSalary;
    private double totalDeduction;
    private double totalSalary;
    private double netIncome;
    private String payrollCurrency;
    private String payrollMonth;

    public Employee(int ID, String department, String nameENG, String jobTitle, String nationality, int absenceDays, double basicSalary, 
                    double allowance, double absencePenalty, double insurance, double incomeTax, double grossSalary, double totalDeduction, double totalSalary,
                    double netIncome, String payrollCurrency, String payrollMonth
                )
    {
        setID(ID);
        setDepartment(department);
        setNameENG(nameENG);
        setJobTitle(jobTitle);
        setNationality(nationality);
        setAbsenceDays(absenceDays);
        setBasicSalary(basicSalary);
        setAllowance(allowance);
        setAbsencePenalty(absencePenalty);
        setInsurance(insurance);
        setIncomeTax(incomeTax);
        setGrossSalary(grossSalary);
        setTotalDeduction(totalDeduction);
        setTotalSalary(totalSalary);
        setNetIncome(netIncome);
        setPayrollCurrency(payrollCurrency);
        setPayrollMonth(payrollMonth);
    }

    public void setID(int ID){
        this.ID = ID;
    }

    public int getID(){
        return ID;
    }

    public void setDepartment(String department){
        this.department = department;
    }

    public String getDepartment(){
        return department;
    }

    public void setNameENG(String nameENG){
        this.nameENG = nameENG;
    }

    public String getNameENG(){
        return nameENG;
    }

    public void setJobTitle(String jobTitle){
        this.jobTitle = jobTitle;
    }

    public String getJobTitle(){
        return jobTitle;
    }

    public void setNationality(String nationality){
        this.nationality = nationality;
    }

    public String getNationality(){
        return nationality;
    }

    public void setAbsenceDays(int absenceDays){
        this.absenceDays = absenceDays;
    }

    public int getAbsenceDays(){
        return absenceDays;
    }

    public void setBasicSalary(double basicSalary){
        this.basicSalary = basicSalary;
    }

    public double getBasicSalary(){
        return basicSalary;
    }

    public void setAllowance(double allowance){
        this.allowance = allowance;
    }

    public double getAllowance(){
        return allowance;
    }

    public void setAbsencePenalty(double absencePenalty){
        this.absencePenalty = absencePenalty;
    }

    public double getAbsencePenalty(){
        return absencePenalty;
    }

    public void setInsurance(double insurance){
        this.insurance = insurance;
    }

    public double getInsurance(){
        return insurance;
    }

    public void setIncomeTax(double incomeTax){
        this.incomeTax = incomeTax;
    }

    public double getIncomeTax(){
        return incomeTax;
    }

    public void setGrossSalary(double grossSalary){
        this.grossSalary = grossSalary;
    }

    public double getGrossSalary(){
        return grossSalary;
    }

    public void setTotalDeduction(double totalDeduction){
        this.totalDeduction = totalDeduction;
    }

    public double getTotalDeduction(){
        return totalDeduction;
    }

    public void setTotalSalary(double totalSalary){
        this.totalSalary = totalSalary;
    }

    public double getTotalSalary(){
        return totalSalary;
    }

    public void setNetIncome(double netIncome){
        this.netIncome = netIncome;
    }

    public double getNetIncome(){
        return netIncome;
    }

    public void setPayrollCurrency(String payrollCurrency){
        this.payrollCurrency = payrollCurrency;
    }

    public String getPayrollCurrency(){
        return payrollCurrency;
    }

    public void setPayrollMonth(String payrollMonth){
        this.payrollMonth = payrollMonth;
    }

    public String getPayrollMonth(){
        return payrollMonth;
    }
}
