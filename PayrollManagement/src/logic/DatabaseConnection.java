package logic;

import java.sql.*;

public class DatabaseConnection {
    // Paths are relative to the working directory (the PayrollManagement project folder).
    public static final String DB_PATH = "src/resources/Database/payroll.db";
    public static final String BACKUP_PATH = "src/resources/Backup/payroll-backup.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
