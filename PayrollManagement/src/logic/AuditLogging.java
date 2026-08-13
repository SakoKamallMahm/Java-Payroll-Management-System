package logic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AuditLogging{
    
    private static AuditLogging instance;
    Scanner input = new Scanner(System.in);

    private AuditLogging(){
    }

    public static synchronized AuditLogging getInstance() {
        if (instance == null) {
            instance = new AuditLogging();
        }
        return instance;
    }
    
    public void logChanges(
        Connection con,
        String user,
        String action,
        String tableName,
        int rowId,
        String field,
        String oldValue,
        String newValue
    ){
        try
        (
            PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO audit_log (username, action, table_name, row_id, field, old_value, new_value, timestamp) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                );
        )
        {
            stmt.setString(1, user);
            stmt.setString(2, action);
            stmt.setString(3, tableName);
            stmt.setInt(4, rowId);
            stmt.setString(5, field);
            stmt.setString(6, oldValue);
            stmt.setString(7, newValue);
            stmt.setTimestamp(8, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.executeUpdate();
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }

    public List<AuditLog> getAllLogs(){
        List<AuditLog> logs = new ArrayList<>();
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM audit_log ORDER BY timestamp DESC")
        )
        {
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        }
        catch(SQLException e){
            System.err.println("Failed to retrieve logs!");
            e.printStackTrace();
        }
        return logs;
    }

    public List<AuditLog> getLogsByUser(String username){
        List<AuditLog> logs = new ArrayList<>();
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM audit_log WHERE username = ? ORDER BY timestamp DESC")
        )
        {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        }
        catch(SQLException e){
            System.err.println("Failed to retrieve logs by user!");
            e.printStackTrace();
        }
        return logs;
    }

    public List<AuditLog> getLogsBetweenDates(String date1, String date2){
        List<AuditLog> logs = new ArrayList<>();
        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(
                "SELECT * FROM audit_log WHERE timestamp BETWEEN ? AND ? ORDER BY timestamp DESC"
            )
        ) {
            stmt.setTimestamp(1, Timestamp.valueOf(date1 + " 00:00:00"));
            stmt.setTimestamp(2, Timestamp.valueOf(date2 + " 23:59:59"));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve logs between dates!");
            e.printStackTrace();
        }
        return logs;
    }

    public List<AuditLog> getLogsByDate(String date){
        List<AuditLog> logs = new ArrayList<>();
        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(
                "SELECT * FROM audit_log WHERE timestamp BETWEEN ? AND ? ORDER BY timestamp DESC"
            )
        ) {
            stmt.setTimestamp(1, Timestamp.valueOf(date + " 00:00:00"));
            stmt.setTimestamp(2, Timestamp.valueOf(date + " 23:59:59"));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve logs by date!");
            e.printStackTrace();
        }
        return logs;
    }

    public List<AuditLog> getLogsByAction(String action){
        List<AuditLog> logs = new ArrayList<>();
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM audit_log WHERE action = ? ORDER BY timestamp DESC")
        )
        {
            stmt.setString(1, action);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        }
        catch(SQLException e){
            System.err.println("Failed to retrieve logs by action!");
            e.printStackTrace();
        }
        return logs;
    }

    public List<AuditLog> getLogsByEmployeeId(int employeeId){
        List<AuditLog> logs = new ArrayList<>();
        try
        (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement("SELECT * FROM audit_log WHERE row_id = ? ORDER BY timestamp DESC")
        )
        {
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                logs.add(new AuditLog(
                    rs.getString("username"),
                    rs.getString("action"),
                    rs.getString("table_name"),
                    rs.getInt("row_id"),
                    rs.getString("field"),
                    rs.getString("old_value"),
                    rs.getString("new_value"),
                    rs.getTimestamp("timestamp")
                ));
            }
        }
        catch(SQLException e){
            System.err.println("Failed to retrieve logs by employee ID!");
            e.printStackTrace();
        }
        return logs;
    }
    
}