package logic;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFTable;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelDocumentGenerator implements EmployeeDataInterface, DocGenerationInterface{

    private EmployeeDataInterface datasource;
    private String currentMonth = CurrentMonth.getCurrentMonth();
    private String filePath = "C:/Users/PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/ExportedXLSX/PayrollFor" + currentMonth + ".xlsx";
    private String sheetName = "Payroll" + currentMonth;
    private String[] header = {"Employee ID", "Department", "Name (ENG)", "Job Title", "Nationality", "Absence Days", "Basic Salary", "Allowance", 
                                "Absence Penalty", "Insurance", "Income Tax", "Gross Salary", "Total Deduction", "Total Salary", "Net Income",
                                "Payroll Currency", "Payroll Month"};
    File outFile = new File(filePath);

    public ExcelDocumentGenerator(EmployeeDataInterface datasource){
        this.datasource = datasource;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        return datasource.getEmployeeInfo(payrollMonth);
    }

    @Override
    public void generate(){
        try{
            AuditLogging logger = AuditLogging.getInstance();
            File myFile = new File(filePath);
            Workbook workBook = new XSSFWorkbook();
            FileOutputStream fileOut = new FileOutputStream(myFile);
            XSSFSheet sheet = (XSSFSheet) workBook.createSheet(sheetName);

            int col = 17;
            Row headerRow = sheet.createRow(0);
            for(int i=0; i<col; i++){
                headerRow.createCell(i).setCellValue(header[i]);
            }

            List<Employee> employees = datasource.getEmployeeInfo(currentMonth);
            int rowCount = 1;
            for(Employee emp : employees){
                Row data = sheet.createRow(rowCount++);
                int cellCount = 0;
                data.createCell(cellCount++).setCellValue(emp.getID());
                data.createCell(cellCount++).setCellValue(emp.getDepartment());
                data.createCell(cellCount++).setCellValue(emp.getNameENG());
                data.createCell(cellCount++).setCellValue(emp.getJobTitle());
                data.createCell(cellCount++).setCellValue(emp.getNationality());
                data.createCell(cellCount++).setCellValue(emp.getAbsenceDays());
                data.createCell(cellCount++).setCellValue(emp.getBasicSalary());
                data.createCell(cellCount++).setCellValue(emp.getAllowance());
                data.createCell(cellCount++).setCellValue(emp.getAbsencePenalty());
                data.createCell(cellCount++).setCellValue(emp.getInsurance());
                data.createCell(cellCount++).setCellValue(emp.getIncomeTax());
                data.createCell(cellCount++).setCellValue(emp.getGrossSalary());
                data.createCell(cellCount++).setCellValue(emp.getTotalDeduction());
                data.createCell(cellCount++).setCellValue(emp.getTotalSalary());
                data.createCell(cellCount++).setCellValue(emp.getNetIncome());
                data.createCell(cellCount++).setCellValue(emp.getPayrollCurrency());
                data.createCell(cellCount++).setCellValue(emp.getPayrollMonth());
            }
            
            AreaReference areaRef = new AreaReference(
                new CellReference(0,0),
                new CellReference(rowCount-1, header.length-1),
                workBook.getSpreadsheetVersion()
                );
            XSSFTable table = sheet.createTable(areaRef);
            table.setName("PayrollTable");
            table.setDisplayName("PayrollTable");
            table.getCTTable().addNewAutoFilter();
            table.setStyleName("TableStyleMedium8");


            if(outFile.exists()) {
                if (!outFile.delete()) {
                    System.err.println("Could not delete existing Excel, export may fail.");
                }
            }
            workBook.write(fileOut);
            workBook.close();
            fileOut.close();
            System.out.println("Excel Created!");
            try
            (
                Connection con = DatabaseConnection.getConnection();
            )
            {
                logger.logChanges(con, "Admin", "Export", "employee_info", 0, "Excel", "Null", "Null");
            }
            catch(SQLException e){
                e.printStackTrace();
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
        
    }
}
