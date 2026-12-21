package logic;

/**
 * Loads the demo employees from seed-data.sql into an empty database.
 * Run from the PayrollManagement folder:  java -cp PayrollManagement.jar logic.SampleData
 * Does nothing if the database already has employees.
 */
public class SampleData {
    public static void main(String[] args) throws Exception {
        int added = DatabaseInitializer.loadSampleData();
        if (added > 0) {
            System.out.println("Added " + added + " sample employees for the current payroll month.");
        } else {
            System.out.println("The database already has employees, so no sample data was added.");
        }
    }
}
