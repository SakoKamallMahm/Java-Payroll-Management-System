package logic;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Makes sure the SQLite database exists before the app uses it.
 *
 * On first launch (no payroll.db, or an empty file with no tables) it creates the
 * Database and Backup folders, builds every table from schema.sql and adds the
 * default login admin / admin123. Schema statements use CREATE TABLE IF NOT EXISTS,
 * so an existing database keeps its tables and data.
 */
public class DatabaseInitializer {

    private static final String SCHEMA_RESOURCE = "/resources/Database/schema.sql";
    private static final String SEED_RESOURCE = "/resources/Database/seed-data.sql";

    static final String DEFAULT_USERNAME = "admin";
    static final String DEFAULT_PASSWORD = "admin123";

    public static void initialize() throws IOException, SQLException {
        Path dbFile = Paths.get(DatabaseConnection.DB_PATH);
        Files.createDirectories(dbFile.toAbsolutePath().getParent());
        Files.createDirectories(Paths.get(DatabaseConnection.BACKUP_PATH).toAbsolutePath().getParent());

        boolean isNew = !Files.exists(dbFile) || Files.size(dbFile) == 0;

        try (Connection con = DatabaseConnection.getConnection()) {
            if (!isNew) {
                isNew = !hasAnyTable(con);
            }

            con.setAutoCommit(false);
            try {
                runScript(con, SCHEMA_RESOURCE);
                if (isNew) {
                    insertDefaultAdmin(con);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }

        if (isNew) {
            System.out.println("Created a new database at " + dbFile.toAbsolutePath());
            System.out.println("Default login: " + DEFAULT_USERNAME + " / " + DEFAULT_PASSWORD
                + " (change this password after your first login)");
        }
    }

    /**
     * Fills an empty employee_info table with demo employees from seed-data.sql.
     * Returns the number of employees added; 0 if the table already had employees.
     */
    public static int loadSampleData() throws IOException, SQLException {
        initialize();
        try (Connection con = DatabaseConnection.getConnection()) {
            if (countEmployees(con) > 0) {
                return 0;
            }
            con.setAutoCommit(false);
            try {
                runScript(con, SEED_RESOURCE);
                int added = countEmployees(con);
                AuditLogging.getInstance().logChanges(con, "System", "Load Sample Data", "employee_info",
                    0, "Sample Data", "Null", added + " employees");
                con.commit();
                return added;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private static boolean hasAnyTable(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' LIMIT 1")) {
            return rs.next();
        }
    }

    private static int countEmployees(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM employee_info")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void insertDefaultAdmin(Connection con) throws SQLException {
        String hashed = new Manager().hashPassword(DEFAULT_PASSWORD);
        try (PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO manager_login (username, password) VALUES (?, ?)")) {
            stmt.setString(1, DEFAULT_USERNAME);
            stmt.setString(2, hashed);
            stmt.executeUpdate();
        }
    }

    private static void runScript(Connection con, String resource) throws IOException, SQLException {
        String sql;
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Missing " + resource + " on the classpath");
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Statement stmt = con.createStatement()) {
            for (String statement : splitStatements(sql)) {
                stmt.executeUpdate(statement);
            }
        }
    }

    /** Splits a script on ';', skipping -- comments and ignoring ';' inside quotes. */
    static List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (!inQuote && c == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-') {
                while (i < sql.length() && sql.charAt(i) != '\n') {
                    i++;
                }
                current.append('\n');
                continue;
            }
            if (c == '\'') {
                inQuote = !inQuote;
            }
            if (c == ';' && !inQuote) {
                addIfNotBlank(statements, current);
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        addIfNotBlank(statements, current);
        return statements;
    }

    private static void addIfNotBlank(List<String> statements, StringBuilder sb) {
        String s = sb.toString().trim();
        if (!s.isEmpty()) {
            statements.add(s);
        }
    }
}
