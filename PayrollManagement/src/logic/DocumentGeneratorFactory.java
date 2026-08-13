package logic;

import java.util.List;

public class DocumentGeneratorFactory implements EmployeeDataInterface{

    private EmployeeDataInterface datasource;

    public DocumentGeneratorFactory(EmployeeDataInterface datasource){
        this.datasource = datasource;
    }

    @Override
    public List<Employee> getEmployeeInfo(String payrollMonth){
        return datasource.getEmployeeInfo(payrollMonth);
    }

    public DocGenerationInterface createDocumentGenerator(String type) {
        switch (type.toLowerCase()) {
            case "pdf":
                return new PDFDocumentGenerator(datasource);
            case "excel":
                return new ExcelDocumentGenerator(datasource);
            default:
                throw new IllegalArgumentException("Unsupported document type: " + type);
        }
    }
}
