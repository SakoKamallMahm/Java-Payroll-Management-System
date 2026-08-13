package logic;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Calendar;
import java.awt.*;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class PDFDocumentGenerator implements DocGenerationInterface, EmployeeDataInterface{

    private EmployeeDataInterface datasource;
    private String currentMonth = CurrentMonth.getCurrentMonth();
    private String filePath = "C:/Users/PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/ExportedPDF/PayrollFor" + currentMonth + ".pdf";
    private String imagePath = "C:/Users//PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/CompanyLogo/Penjwen-Letterhead-3.png";
    private String font1Path = "C:/Users//PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/Fonts/micross.ttf";
    private String font2Path = "C:/Users//PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/Fonts/times.ttf";
    private String savePath = "C:/Users/PHANTOM/OneDrive/Desktop/Files/practices/PayrollManagement/ExportedPDF/PayrollFor" + currentMonth + ".pdf";

    public PDFDocumentGenerator(EmployeeDataInterface datasource){
        this.datasource = datasource;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        return datasource.getEmployeeInfo(payrollMonth);
    }

    public void generate() throws IOException {
        String currentMonth = CurrentMonth.getCurrentMonth();
        File outFile = new File(filePath);
        
        AuditLogging logger = AuditLogging.getInstance();
        PDDocument doc = new PDDocument();
        PDRectangle landscape = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
        PDPage firstPage = new PDPage(landscape);
        PDDocumentInformation docInfo = doc.getDocumentInformation();
        PDPageContentStream content = new PDPageContentStream(doc, firstPage);
        TableClass tableClass = new TableClass(content, doc);
        try 
        {
            PDImageXObject image1 = PDImageXObject.createFromFile(
                imagePath, doc
                );
            File myFont1 = new File(font1Path);
            File myFont2 = new File(font2Path);
            PDFont font1 = PDType0Font.load(doc, myFont1);
            PDFont font2 = PDType0Font.load(doc, myFont2);

            doc.addPage(firstPage);

            content.drawImage(image1, 25, 500, 120, 60);

            content.beginText();
            content.setFont(font1, 16);
            content.setLeading(25.0f);
            content.newLineAtOffset(155, 525);
            String companyName = "Penjwen Company for Industrial Investment Ltd.";
            content.showText(companyName);
            content.newLine();
            String Header = "Payroll";
            content.showText(Header);
            content.newLine();
            String Month = currentMonth;
            content.showText(Month);
            content.setFont(font2, 8f);
            content.endText();

            int[] cellWidth = {55,50,50,60,55,50,68,50,55,55,68,55,50,68,60};
            tableClass.setFont(font2, 8f);
            tableClass.setTable(cellWidth, 25, 430, 0);
            tableClass.setTableFont(Color.BLACK);

            Color tableHeaderColor = new Color(200, 200, 200);
            Color tableBodyColor = new Color(248, 249, 250);

            tableClass.checkPageSize("Employee ID", tableHeaderColor);
            tableClass.checkPageSize("Department", tableHeaderColor);
            tableClass.checkPageSize("Nationality", tableHeaderColor);
            tableClass.checkPageSize("Absence Days", tableHeaderColor);
            tableClass.checkPageSize("Basic Salary", tableHeaderColor);
            tableClass.checkPageSize("Allowance", tableHeaderColor);
            tableClass.checkPageSize("Absence Penalty", tableHeaderColor);
            tableClass.checkPageSize("Insurance", tableHeaderColor);
            tableClass.checkPageSize("Income Tax", tableHeaderColor);
            tableClass.checkPageSize("Gross Salary", tableHeaderColor);
            tableClass.checkPageSize("Total Deduction", tableHeaderColor);
            tableClass.checkPageSize("Total Salary", tableHeaderColor);
            tableClass.checkPageSize("Net Income", tableHeaderColor);
            tableClass.checkPageSize("Payroll Currency", tableHeaderColor);
            tableClass.checkPageSize("Payroll Month", tableHeaderColor);

            List<Employee> employees = datasource.getEmployeeInfo(currentMonth);

            for(Employee emp: employees){
                tableClass.checkPageSize(String.valueOf(emp.getID()), tableBodyColor);
                tableClass.checkPageSize(emp.getDepartment(), tableBodyColor);
                tableClass.checkPageSize(emp.getNationality(), tableBodyColor);
                tableClass.checkPageSize(String.valueOf(emp.getAbsenceDays()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getBasicSalary()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getAllowance()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getAbsencePenalty()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getInsurance()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getIncomeTax()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getGrossSalary()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getTotalDeduction()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getTotalSalary()), tableBodyColor);
                tableClass.checkPageSize(String.format("%.2f", emp.getNetIncome()), tableBodyColor);
                tableClass.checkPageSize(emp.getPayrollCurrency(), tableBodyColor);
                tableClass.checkPageSize(emp.getPayrollMonth(), tableBodyColor);
            }

            docInfo.setAuthor("Admin");
            docInfo.setTitle("Payroll");
            docInfo.setCreator("Payroll Management System");
            docInfo.setSubject("Payroll Month For " + currentMonth);
            docInfo.setCreationDate(Calendar.getInstance());
            docInfo.setKeywords("Payroll, Automated PDF Generator");

            content.close();

            if(outFile.exists()) {
                if (!outFile.delete()) {
                    System.err.println("Could not delete existing PDF, export may fail.");
                }
            }
            tableClass.close();
            doc.save(outFile);
            doc.save(savePath);
            System.out.println("PDF Exported Successfully!");
            doc.close();
            try
            (
                Connection con = DatabaseConnection.getConnection();
            )
            {
                logger.logChanges(con, "Admin", "Export", "employee_info", 0, "PDF", "Null", "Null");
            }
            catch(SQLException e){
                e.printStackTrace();
            }
        } catch (IOException e) {
            System.err.println("PDF Failed To Export!");
            e.printStackTrace();
        }
    }

    private static class TableClass{
        private PDDocument doc;
        PDPageContentStream content;
        private int[] colWidth;
        private int cellHeight;
        private int yPosition;
        private int xPosition;
        private int colPosition = 0;
        private int xInitialPosition;
        private Color fontColor;
        private PDFont currentFont;
        private float currentFontSize;

        public TableClass(PDPageContentStream content, PDDocument doc){
            this.content = content;
            this.doc = doc;
        }

        void setFont(PDFont currentFont, float currentFontSize){
            this.currentFont = currentFont;
            this.currentFontSize = currentFontSize;
        }

        void setTable(int[] colWidth, int cellHeight, int yPosition, int xPosition){
            this.colWidth = colWidth;
            this.cellHeight = cellHeight;
            this.yPosition = yPosition;
            this.xPosition = xPosition;
            xInitialPosition = xPosition;
        }

        void setTableFont(Color fontColor){
            this.fontColor = fontColor;
        }

        void checkPageSize(String text, Color fillColor) throws IOException{
            final int MIN_Y_POSITION = 1;
            if (yPosition - cellHeight < MIN_Y_POSITION) {
                PDPage newPage = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()));
                PDPageContentStream newContent = null;
                try{                            
                    content.close();
                    doc.addPage(newPage);

                    newContent = new PDPageContentStream(doc, newPage);
                    this.content = newContent;

                    yPosition = 570;

                    newContent.setFont(currentFont, currentFontSize);
                    addCell(text, fillColor);
                }catch(IOException e){
                    e.printStackTrace();
                }
            }
            else{
                addCell(text, fillColor);
            }
        }

        void addCell(String text, Color fillColor) {
            try {
                content.setStrokingColor(1f);

                if (fillColor != null) {
                    content.setNonStrokingColor(fillColor);
                }
                content.addRect(xPosition, yPosition, colWidth[colPosition], cellHeight);

                if (fillColor == null) {
                    content.stroke();
                } else {
                    content.fillAndStroke();
                }

                content.beginText();
                content.setNonStrokingColor(fontColor);

                String safeText = text == null ? "" : text;

                content.newLineAtOffset(xPosition + 5, yPosition + 10);
                content.showText(safeText);
                content.endText();

                xPosition = xPosition + colWidth[colPosition];
                colPosition++;

                if (colPosition == colWidth.length) {
                    colPosition = 0;
                    xPosition = xInitialPosition;
                    yPosition -= cellHeight;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        void close() throws IOException{
            if(content!=null){
                content.close();
            }
        }

    }
}
