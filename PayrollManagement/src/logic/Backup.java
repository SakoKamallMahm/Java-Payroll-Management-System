package logic;

import java.io.IOException;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.SQLException;

public class Backup {
    public static boolean performBackup(){
        AuditLogging logger = AuditLogging.getInstance();
        System.out.println("Backing up file...");
        try {
            System.out.println("Initializing");
            Files.copy(
                Paths.get("src/resources/Database/payroll.db"),
                Paths.get("src/resources/Backup/payroll-backup.db"),
                StandardCopyOption.REPLACE_EXISTING
            );
            System.out.println("Backup complete!");
            try
            (
                Connection con = DatabaseConnection.getConnection();
            )
            {
                logger.logChanges(con, "System", "Perform BackUp", "All Tables", 0, "BackUp", "Null", "Null");
                return true;
            }
            catch(SQLException e){
                e.printStackTrace();
                return false;
            }
        } catch (IOException e) {
            System.err.println("Error occured during backup process!");
            e.printStackTrace();
            return false;
        }
    }

}
