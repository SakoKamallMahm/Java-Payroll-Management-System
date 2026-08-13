package logic;

import java.util.*;

public class InfoStructure implements EmployeeDataInterface{
    
    Scanner input = new Scanner(System.in);
    private EmployeeDataInterface dataSource;
    String currentMonth = CurrentMonth.getCurrentMonth();

    public InfoStructure(EmployeeDataInterface dataSource){
        this.dataSource = dataSource;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth) {
        return dataSource.getEmployeeInfo(currentMonth);
    }

    public List<Employee> structureData(){
        return getEmployeeInfo(currentMonth);
    }
}
