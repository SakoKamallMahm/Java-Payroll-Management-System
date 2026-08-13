package logic;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Display {
    private final InfoStructure INFO;
    private final AuditLogging logger = AuditLogging.getInstance();

    public Display(EmployeeDataInterface datasource){
        this.INFO = new InfoStructure(datasource);
    }

    public List<Employee> getStructuredData(){
        List<Employee> rows = INFO.structureData();
        try (Connection con = DatabaseConnection.getConnection()) {
            logger.logChanges(con, "Admin", "Display Information", "employee_info", 0, "display", "Null", "Null");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }
}
