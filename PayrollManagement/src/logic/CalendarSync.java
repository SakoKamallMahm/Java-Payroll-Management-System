package logic;

import java.util.List;
public class CalendarSync implements EmployeeDataInterface{
    EmployeeManagement employees = new EmployeeManagement();
    
    private EmployeeDataInterface dataSource;
    private String syncDate;

    public CalendarSync(EmployeeDataInterface dataSource, String syncDate){
        this.syncDate = syncDate;
        this.dataSource = dataSource;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        return dataSource.getEmployeeInfo(syncDate);
    }
    
    public List<Employee> syncDate(){
        return getEmployeeInfo(syncDate);
    }
}