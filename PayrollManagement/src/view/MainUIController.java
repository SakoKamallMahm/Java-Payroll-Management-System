package view;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import javafx.event.EventTarget;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import logic.AuditLog;
import logic.CurrentMonth;
import logic.Employee;
import logic.Manager;
import logic.ManagerFacade;

public class MainUIController {

    private static final int PAGE_SIZE = 30;

    private int employeePageIndex = 0;
    private List<Employee> allEmployees = new java.util.ArrayList<>();
    private List<Employee> filteredEmployees = new java.util.ArrayList<>();

    private int auditPageIndex = 0;
    private List<AuditLog> allLogs = new java.util.ArrayList<>();

    @FXML private HBox paginationBar;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Label pageInfoLabel;

    private enum DisplayMode {
        EMPLOYEES,
        AUDIT_LOGS
    }

    private DisplayMode currentDisplayMode = DisplayMode.EMPLOYEES;
    private String currentMonth = CurrentMonth.getCurrentMonth();
    private Manager manager;
    private ManagerFacade managerFacade;
    private Stage stage;
    private Parent selectedRow = null;
    private Employee selectedEmployee = null;
    private String date1 = null;
    private String date2 = null;
    private boolean searchedByMonth = false;
    private String syncedMonth;

    @FXML private Label empCountLabel;
    @FXML private Label getLogsLabel;
    @FXML private HBox auditFilterBox;
    @FXML private Button userFilterButton;
    @FXML private Button betweenDatesFilterButton;
    @FXML private Button dateFilterButton;
    @FXML private Button actionFilterButton;
    @FXML private Button employeeIdFilterButton;
    @FXML private Button searchPayrollMonthButton;

    public void setManager(Manager manager){
        this.manager = manager;
    }

    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
    }

    public void setStage(Stage stage){
        this.stage = stage;
    }

    @FXML
    private AnchorPane mainContainer;
    
    @FXML
    private VBox empRows;

    @FXML
    private HBox buttonsBox;

    @FXML
    private Label noEmpLabel;

    @FXML
    private Label payrollManagement;

    @FXML
    private Button removeEmployeeButton;

    @FXML
    private Button displayButton;

    @FXML
    private Button auditLogButton;

    @FXML
    private Button backupButton;

    @FXML
    private Button payrollRolloverButton;

    @FXML
    private Button signOutButton;

    @FXML
    private Button addEmployeeButton;

    @FXML
    private Button exportButton;

    @FXML
    private TextField searchBar;

    @FXML
    private ImageView searchIcon;

    @FXML
    public void handleSignOutButton() throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml"));
        Parent root = loader.load();
        
        LoginPageController controller = loader.getController();
        controller.setStage(stage);
        controller.setManager(manager);
        controller.setManagerFacade(managerFacade);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Penjwen Group Payroll - Login");
        stage.show();

        noEmpLabel.setText("No Employees Found");
        clearSelection();
        handleBackupButton();
    }

    @FXML
    public void handleRemoveEmployeeButton() {
        if (selectedEmployee != null) {
            boolean confirmed = showDeleteConfirmationDialog(selectedEmployee);
            if(confirmed){                
                managerFacade.removeEmployee(selectedEmployee.getID());
                
                handleDisplayButton();
                
                removeEmployeeButton.setVisible(false);
                selectedRow = null;
                selectedEmployee = null;
            }
        }
    }

    private boolean showDeleteConfirmationDialog(Employee employee) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ConfirmationDialog.fxml"));
            Parent root = loader.load();
            
            ConfirmationDialogController controller = loader.getController();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Confirm Deletion");
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            dialogStage.initOwner(stage);
            dialogStage.setResizable(false);
            
            dialogStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            dialogStage.setScene(scene);
            
            controller.setDialogStage(dialogStage);
            controller.setEmployee(employee);
            
            dialogStage.showAndWait();
            
            return controller.isDeleteConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    public void handleDisplayButton() {
        searchedByMonth = false;
        empRows.setPrefWidth(2700); // employees table width
        currentDisplayMode = DisplayMode.EMPLOYEES;

        allEmployees = managerFacade.displayEmployees();
        filteredEmployees = new java.util.ArrayList<>(allEmployees);
        employeePageIndex = 0;

        // Employees screen UI
        buttonsBox.setVisible(true);
        searchBar.setVisible(true);
        searchIcon.setVisible(true);
        payrollManagement.setText("Payroll Management");

        // Hide audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(false);
        if (auditFilterBox != null) auditFilterBox.setVisible(false);
        if (searchPayrollMonthButton != null) searchPayrollMonthButton.setVisible(true);
        if (empCountLabel != null) empCountLabel.setVisible(true);

        if (searchBar != null && !searchBar.getText().trim().isEmpty()) {
            performIntelligentSearch(searchBar.getText().trim());
        } else {
            filteredEmployees = new ArrayList<>(allEmployees);
        }

        renderEmployeesPage();
        updateSearchResultsDisplay();
    }

    @FXML
    public void handleAuditLogButton() {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        clearFilter();
        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogs(); // make sure ManagerFacade.displayLogs() returns List<AuditLog>
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);
        if (searchPayrollMonthButton != null) searchPayrollMonthButton.setVisible(false);
        if (empCountLabel != null) empCountLabel.setVisible(false);

        renderAuditLogsPage();
    }

    private HBox createAuditLogHeader() {
        HBox headerRow = new HBox();
        headerRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        headerRow.setSpacing(20);
        headerRow.setStyle("-fx-background-color: #E8E8E8;");
        headerRow.setPrefHeight(80);
        headerRow.setPrefWidth(2700);

        headerRow.getChildren().addAll(
            createHeaderLabel("Username", 150, false),
            createHeaderLabel("Action", 120, true),
            createHeaderLabel("Table Name", 150, false),
            createHeaderLabel("Row ID", 100, true),
            createHeaderLabel("Field", 150, false),
            createHeaderLabel("Old Value", 200, true),
            createHeaderLabel("New Value", 200, false),
            createHeaderLabel("Timestamp", 200, true)
        );

        return headerRow;
    }

    private Label createHeaderLabel(String text, double width, boolean alternateColor) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setPrefHeight(78);
        label.setWrapText(true);
        label.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        if (alternateColor) {
            label.setStyle("-fx-background-color: #DBDBDB;");
        }
        
        return label;
    }

    private void renderEmployeesPage() {
        empRows.getChildren().clear();
        empRows.getChildren().add(createEmployeeHeader()); // keep your header

        if (filteredEmployees.isEmpty() && searchedByMonth==false) {
            noEmpLabel.setText("No employees for " + currentMonth);
            noEmpLabel.setVisible(true);
            empCountLabel.setText("Employees found: " + managerFacade.getEmployeeCount());
            empCountLabel.setVisible(true);
            updatePaginationUIForEmployees();
            return;
        } 
        else if(filteredEmployees.isEmpty() && searchedByMonth==true){
            noEmpLabel.setText("No employees for " + syncedMonth);
            noEmpLabel.setVisible(true);
            empCountLabel.setText("Employees found: " + managerFacade.getEmployeeCount());
            empCountLabel.setVisible(true);
            updatePaginationUIForEmployees();
            return;
        } else {
            noEmpLabel.setVisible(false);
        }

        List<Employee> page = pageSlice(filteredEmployees, employeePageIndex);
        int index = 0;
        for (Employee employees : page) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Employees.fxml"));
                Parent row = loader.load();

                row.setStyle(index % 2 == 0 ? "-fx-background-color: #F5F5F5;" : "-fx-background-color: #bababaff;");
                final Employee currentEmployee = employees;

                row.setOnMouseClicked(e -> {
                    if (e.getClickCount() == 1) {
                        e.consume();
                        clearSelection();
                        selectedRow = row;
                        selectedEmployee = currentEmployee;
                        row.setStyle("-fx-background-color: #D0E8FF;");
                        if (removeEmployeeButton != null){
                            boolean isCurrentMonth = currentEmployee.getPayrollMonth() != null && 
                                               currentEmployee.getPayrollMonth().equals(currentMonth);
                        removeEmployeeButton.setVisible(isCurrentMonth);
                        }
                    }
                });

                EmployeesController controller = loader.getController();
                controller.setEmployee(employees);
                controller.setMainController(this);

                empRows.getChildren().add(row);
                index++;
                empCountLabel.setText("Employees found: " + managerFacade.getEmployeeCount());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        updatePaginationUIForEmployees();
    }

    private void renderAuditLogsPage() {
        empRows.getChildren().clear();
        empRows.getChildren().add(createAuditLogHeader()); // keep your header

        if (allLogs.isEmpty()) {
            noEmpLabel.setText("No audit logs found");
            noEmpLabel.setVisible(true);
            updatePaginationUIForLogs();
            return;
        } else {
            noEmpLabel.setVisible(false);
        }

        List<AuditLog> page = pageSlice(allLogs, auditPageIndex);
        int index = 0;
        for (AuditLog log : page) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("AuditLogs.fxml"));
                Parent row = loader.load();
                row.setStyle(index % 2 == 0 ? "-fx-background-color: #F5F5F5;" : "-fx-background-color: #bababaff;");

                AuditLogsController controller = loader.getController();
                controller.setAuditLog(log);

                empRows.getChildren().add(row);
                index++;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        updatePaginationUIForLogs();
    }
    
    private HBox createEmployeeHeader() {
        HBox headerRow = new HBox();
        headerRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        headerRow.setSpacing(20);
        headerRow.setStyle("-fx-background-color: #E8E8E8;");
        headerRow.setPrefHeight(80);
        headerRow.setPrefWidth(2700);

        headerRow.getChildren().addAll(
            createHeaderLabel("ID", 100, false),
            createHeaderLabel("Employee Name", 150, true),
            createHeaderLabel("Department", 150, false),
            createHeaderLabel("Job Title", 150, true),
            createHeaderLabel("Nationality", 100, false),
            createHeaderLabel("Absence Days", 100, true),
            createHeaderLabel("Basic Salary", 150, false),
            createHeaderLabel("Allowance", 150, true),
            createHeaderLabel("Absence Penalty", 150, false),
            createHeaderLabel("Insurance", 150, true),
            createHeaderLabel("Income Tax", 150, false),
            createHeaderLabel("Gross Salary", 150, true),
            createHeaderLabel("Total Deduction", 150, false),
            createHeaderLabel("Total Salary", 150, true),
            createHeaderLabel("Net Income", 150, false),
            createHeaderLabel("Payroll Currency", 150, true),
            createHeaderLabel("Payroll Month", 100, false)
        );

        return headerRow;
    }

    public void clearSelection() {
        if (selectedRow != null) {
            int rowIndex = empRows.getChildren().indexOf(selectedRow) - 1; // -1 because first row is header
            if(rowIndex>=0){
                if (rowIndex % 2 == 0) {
                    selectedRow.setStyle("-fx-background-color: #F5F5F5;");
                } else {
                    selectedRow.setStyle("-fx-background-color: #bababaff;");
                }
            }
        }
        
        selectedRow = null;
        selectedEmployee = null;
        
        if (removeEmployeeButton != null) {
            removeEmployeeButton.setVisible(false);
        }
    }

    public void handleEditEmployee(int employeeId, String fieldType, String newValue) {
        managerFacade.editEmployee(employeeId, fieldType, newValue);
        System.out.println("Updated " + fieldType + " for employee ID: " + employeeId + " to: " + newValue);

        handleDisplayButton();
    }

    public Employee getSelectedEmployee() {
        return selectedEmployee;
    }

    public void showAbsenceDaysPopup(Employee emp){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AbsenceDaysPopup.fxml"));
            Parent root = loader.load();
            
            AbsenceDaysPopupController controller = loader.getController();
            
            Stage PopupStage = new Stage();
            PopupStage.setTitle("Edit Absence Days");
            PopupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            PopupStage.initOwner(stage);
            PopupStage.setResizable(false);
            
            PopupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            PopupStage.setScene(scene);
            
            controller.setDialogStage(PopupStage);
            controller.setEmployee(emp);
            controller.setMainController(this);
            
            PopupStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize(){
        setupSearchFunctionality();

        setupButtonEffects();

        if (paginationBar != null) {
            paginationBar.setVisible(false);
        }

        if (getLogsLabel != null) getLogsLabel.setVisible(false);
        if (auditFilterBox != null) auditFilterBox.setVisible(false);

        if (searchPayrollMonthButton != null) searchPayrollMonthButton.setVisible(true);

        if(empCountLabel !=null ) empCountLabel.setVisible(true);

        if (mainContainer != null) {
            mainContainer.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (displayButton != null) {
            displayButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (auditLogButton != null) {
            auditLogButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (backupButton != null) {
            backupButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (payrollRolloverButton != null) {
            payrollRolloverButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (signOutButton != null) {
            signOutButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (addEmployeeButton != null) {
            addEmployeeButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (exportButton != null) {
            exportButton.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        if (searchBar != null) {
            searchBar.setOnMouseClicked(e -> {
                if (!isClickOnEmployeeRow(e.getTarget())) {
                    clearSelection();
                }
            });
        }

        Platform.runLater(() -> {
            Scene scene = empRows.getScene();
            if (scene != null) {
                scene.setOnMouseClicked(e -> {
                    if (!isClickOnEmployeeRow(e.getTarget())) {
                        clearSelection();
                    }
                });
            }
        });
    }

    private boolean isClickOnEmployeeRow(EventTarget target) {
        if (target instanceof Node) {
            Node node = (Node) target;
            while (node != null) {
                if (empRows.getChildren().contains(node)) {
                    return true;
                }
                node = node.getParent();
            }
        }
        return false;
    }

    private void setupButtonEffects() {
        // Add null checks for all buttons before setting up effects
        
        // Display Button Effects
        if (displayButton != null) {
            setupButtonHoverEffect(displayButton, "#C4E2FF", "#96bfe6", "#a6d4ff");
        }
        
        // Audit Log Button Effects
        if (auditLogButton != null) {
            setupButtonHoverEffect(auditLogButton, "#C4E2FF", "#96bfe6", "#a6d4ff");
        }
        
        // Backup Button Effects
        if (backupButton != null) {
            setupButtonHoverEffect(backupButton, "#C4E2FF", "#96bfe6", "#a6d4ff");
        }
        
        // Payroll Rollover Button Effects
        if (payrollRolloverButton != null) {
            setupButtonHoverEffect(payrollRolloverButton, "#C4E2FF", "#96bfe6", "#a6d4ff");
        }
        
        // Sign Out Button Effects
        if (signOutButton != null) {
            setupButtonHoverEffect(signOutButton, "#C4E2FF", "#96bfe6", "#a6d4ff");
        }
        
        // Add Employee Button Effects - FIXED: Use correct variable name
        if (addEmployeeButton != null) {
            setupButtonHoverEffect(addEmployeeButton, "#5EFF82", "#4EE86E", "#3FD65F");
        }
        
        // Remove Employee Button Effects  
        if (removeEmployeeButton != null) {
            setupButtonHoverEffect(removeEmployeeButton, "#FF3D3D", "#FF2222", "#E01E1E");
        }
        
        // Export Button Effects
        if (exportButton != null) {
            setupButtonHoverEffect(exportButton, "#FFCE00", "#FFB700", "#E6A300");
        }

        if(prevPageButton !=null){
            setupButtonHoverEffect(prevPageButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(nextPageButton !=null){
            setupButtonHoverEffect(nextPageButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(userFilterButton !=null){
            setupButtonHoverEffect(userFilterButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(betweenDatesFilterButton !=null){
            setupButtonHoverEffect(betweenDatesFilterButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(dateFilterButton !=null){
            setupButtonHoverEffect(dateFilterButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(actionFilterButton !=null){
            setupButtonHoverEffect(actionFilterButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if(employeeIdFilterButton !=null){
            setupButtonHoverEffect(employeeIdFilterButton, " #E0E0E0", " #c6c6c6ff", "#aeaeaeff");
        }

        if (searchPayrollMonthButton != null) {
            setupButtonHoverEffect(searchPayrollMonthButton, "#E0E0E0", "#c6c6c6ff", "#aeaeaeff");
        }
    }

    private void setupButtonHoverEffect(Button button, String normalColor, String hoverColor, String pressedColor) {
        // Add null check at the beginning
        if (button == null) {
            System.err.println("Warning: Button is null in setupButtonHoverEffect");
            return;
        }
        
        // Store the original style
        String baseStyle = button.getStyle();
        
        // Mouse entered (hover)
        button.setOnMouseEntered(e -> {
            String newStyle = updateBackgroundColor(baseStyle, hoverColor);
            button.setStyle(newStyle);
        });
        
        // Mouse exited (no hover)
        button.setOnMouseExited(e -> {
            String newStyle = updateBackgroundColor(baseStyle, normalColor);
            button.setStyle(newStyle);
        });
        
        // Mouse pressed
        button.setOnMousePressed(e -> {
            String newStyle = updateBackgroundColor(baseStyle, pressedColor);
            button.setStyle(newStyle);
        });
        
        // Mouse released (back to hover if still hovering)
        button.setOnMouseReleased(e -> {
            if (button.isHover()) {
                String newStyle = updateBackgroundColor(baseStyle, hoverColor);
                button.setStyle(newStyle);
            } else {
                String newStyle = updateBackgroundColor(baseStyle, normalColor);
                button.setStyle(newStyle);
            }
        });
    }

    private String updateBackgroundColor(String currentStyle, String newColor) {
        String style = currentStyle.replaceAll("-fx-background-color:\\s*[^;]+;?", "");
        return style + " -fx-background-color: " + newColor + ";";
    }

    @FXML
    private void handleAddEmployeeButton(){
        boolean confirmed = showAddEmployeePopup();
        if(confirmed){
            handleDisplayButton();
        }
    }

    private boolean showAddEmployeePopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddEmployeePopup.fxml"));
            Parent root = loader.load();
            
            AddEmployeePopupController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Employee Addition");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            controller.setManagerFacade(managerFacade);
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void handleBackupButton(){
        boolean confirmed = showBackupPopup();
        if(confirmed){
            return;
        }
    }

    private boolean showBackupPopup(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("BackupPopup.fxml"));
            Parent root = loader.load();
            
            BackupPopupController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Backup In Progress");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            controller.setManagerFacade(managerFacade);
            controller.setParentStage(stage);
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void handlePayrollRolloverButton(){
        if(managerFacade.payrollRollover()){
            boolean confirmed = showPayrollRolloverSuccessPopup();
            if(confirmed){
                return;
            }
        }
        else{
            boolean confirmed = showPayrollRolloverFailPopup();
            if(confirmed){
                return;
            }
        }
    }

    private boolean showPayrollRolloverSuccessPopup(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("PayrollRolloverSuccess.fxml"));
            Parent root = loader.load();
            
            PayrollRolloverSuccessController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Payroll Rollover Success");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean showPayrollRolloverFailPopup(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("PayrollRolloverFail.fxml"));
            Parent root = loader.load();
            
            PayrollRolloverFailController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Payroll Rollover Failed");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void handleExportButton(){
        showExportPopup();
    }

    private boolean showExportPopup(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ExportPopup.fxml"));
            Parent root = loader.load();
            
            ExportPopupController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Export Payroll");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);

            controller.setPopupStage(popupStage);
            controller.setManagerFacade(managerFacade);
            controller.setParentStage(stage);

            controller.setMonthLabel();
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int totalPages(int totalItems) {
        return (totalItems == 0) ? 1 : ((totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private <T> List<T> pageSlice(List<T> src, int pageIndex) {
        int from = pageIndex * PAGE_SIZE;
        if (from >= src.size()) return java.util.Collections.emptyList();
        int to = Math.min(from + PAGE_SIZE, src.size());
        return src.subList(from, to);
    }

    private void updatePaginationUIForEmployees() {
        int tp = totalPages(filteredEmployees.size());
        pageInfoLabel.setText("Page " + (employeePageIndex + 1) + " / " + tp);
        prevPageButton.setDisable(employeePageIndex <= 0);
        nextPageButton.setDisable(employeePageIndex >= tp - 1);
        paginationBar.setVisible(true);
    }

    private void updatePaginationUIForLogs() {
        int tp = totalPages(allLogs.size());
        pageInfoLabel.setText("Page " + (auditPageIndex + 1) + " / " + tp);
        prevPageButton.setDisable(auditPageIndex <= 0);
        nextPageButton.setDisable(auditPageIndex >= tp - 1);
        paginationBar.setVisible(true);
    }

    @FXML
    private void handleNextPage() {
        if (currentDisplayMode == DisplayMode.EMPLOYEES) {
            int tp = totalPages(filteredEmployees.size());
            if (employeePageIndex < tp - 1) {
                employeePageIndex++;
                renderEmployeesPage();
            }
        } else {
            int tp = totalPages(allLogs.size());
            if (auditPageIndex < tp - 1) {
                auditPageIndex++;
                renderAuditLogsPage();
            }
        }
    }

    @FXML
    private void handlePrevPage() {
        if (currentDisplayMode == DisplayMode.EMPLOYEES) {
            if (employeePageIndex > 0) {
                employeePageIndex--;
                renderEmployeesPage();
            }
        } else {
            if (auditPageIndex > 0) {
                auditPageIndex--;
                renderAuditLogsPage();
            }
        }
    }

        @FXML
    public void handleUserFilter() {
        String user = showGetLogByUserPopup();
        if(user!=null){
            displayLogByUser(user);
        }
    }

    private String showGetLogByUserPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GetLogByUser.fxml"));
            Parent root = loader.load();
            
            GetLogByUserController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search logs by user");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.getUser();
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void displayLogByUser(String user) {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogByUser(user);
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);

        renderAuditLogsPage();
    }

    @FXML
    public void handleBetweenDatesFilter() {
        showGetLogByBetweenDatesPopup();
        if(date1!=null && date2!=null){
            displayLogByBetweenDates(date1, date2);
        }
    }

    private void showGetLogByBetweenDatesPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GetLogsByBetweenDates.fxml"));
            Parent root = loader.load();
            
            GetLogsByBetweenDatesController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search logs by between dates");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();

            date1 = controller.getDate1();
            date2 = controller.getDate2();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void displayLogByBetweenDates(String date1, String date2) {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogByBetweenDates(date1, date2);
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);

        renderAuditLogsPage();
    }

    @FXML
    public void handleDateFilter() {
        String date = showGetLogByDatePopup();
        if(date!=null){
            displayLogByDate(date);
        }
    }

    private String showGetLogByDatePopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GetLogByDate.fxml"));
            Parent root = loader.load();
            
            GetLogByDateController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search logs by between dates");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();

            return controller.getDate();
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void displayLogByDate(String date) {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogByDate(date);
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);

        renderAuditLogsPage();
    }

    @FXML
    public void handleActionFilter() {
        String action = showGetLogByActionPopup();
        if(action!=null){  
            displayLogByAction(action);
        }
    }

    private String showGetLogByActionPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GetLogByAction.fxml"));
            Parent root = loader.load();
            
            GetLogByActionController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search logs by action");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.getAction();
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void displayLogByAction(String action) {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogByAction(action);
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);

        renderAuditLogsPage();
    }

    @FXML
    public void handleEmployeeIdFilter() {
        int empID = showGetLogByEmpIDPopup();
        if(empID>0){
            displayLogByEmpID(empID);
        }
    }

    private int showGetLogByEmpIDPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GetLogByEmployeeID.fxml"));
            Parent root = loader.load();
            
            GetLogByEmployeeIDController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search logs by user");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.getEmpID();
            
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public void displayLogByEmpID(int empID) {
        empRows.setPrefWidth(1270); // audit logs width you wanted
        currentDisplayMode = DisplayMode.AUDIT_LOGS;

        allLogs.clear();

        // Load all logs (once) and show page 1
        if (allLogs.isEmpty()) {
            allLogs = managerFacade.displayLogByEmpID(empID);
        }
        auditPageIndex = 0;

        // Audit logs screen UI
        buttonsBox.setVisible(false);
        searchBar.setVisible(false);
        searchIcon.setVisible(false);
        payrollManagement.setText("Audit Logs");

        // Show audit filter elements
        if (getLogsLabel != null) getLogsLabel.setVisible(true);
        if (auditFilterBox != null) auditFilterBox.setVisible(true);

        renderAuditLogsPage();
    }

    @FXML
    public void handleSearchPayrollMonth() {
        syncedMonth = ShowSearchPayrollMonthPopup();
        System.out.println("Selected month from date picker: " + syncedMonth);
        if(syncedMonth!=null && !syncedMonth.isEmpty()){
            System.out.println("After search filter - employees count: " + filteredEmployees.size());
            loadEmployeesForSelectedMonth(syncedMonth);
            
            employeePageIndex = 0;
            renderEmployeesPage();
        }
    }

    private String ShowSearchPayrollMonthPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SearchPayrollMonth.fxml"));
            Parent root = loader.load();
            
            SearchPayrollMonthController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Search payroll month");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(stage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupgStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.getPayrollMonth();
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void loadEmployeesForSelectedMonth(String month) {
        searchedByMonth = true;
        if (month.equals(currentMonth)) {
            // Load current month employees using existing method
            allEmployees = managerFacade.displayEmployees();
        } else {
            // Load employees for specific month using your new method
            allEmployees = managerFacade.displayEmployeeByMonth(month);
        }

        if (searchBar != null && !searchBar.getText().trim().isEmpty()) {
            performIntelligentSearch(searchBar.getText().trim());
        } else {
            filteredEmployees = new ArrayList<>(allEmployees);
            updateSearchResultsDisplay();
        }
    }

    public void clearFilter() {

        allEmployees = managerFacade.displayEmployees();
        filteredEmployees = new ArrayList<>(allEmployees);
        employeePageIndex = 0;
        renderEmployeesPage();
        updateSearchResultsDisplay();
    }

    private void setupSearchFunctionality() {
        if (searchBar != null) {
            searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
                performIntelligentSearch(newValue.trim());
            });
        }
    }

    private void performIntelligentSearch(String searchText) {
        if (currentDisplayMode != DisplayMode.EMPLOYEES) {
            return; // Only search in employee mode
        }
        
        if (searchText.isEmpty()) {
            // Reset to show all employees
            filteredEmployees = new ArrayList<>(allEmployees);
        } else {
            filteredEmployees = intelligentEmployeeSearch(allEmployees, searchText);
        }
        
        employeePageIndex = 0; // Reset to first page
        renderEmployeesPage();
    }

    private List<Employee> intelligentEmployeeSearch(List<Employee> employees, String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            return new ArrayList<>(employees);
        }
        
        String search = searchText.trim().toLowerCase();
        List<Employee> results = new ArrayList<>();
        
        // Priority 1: If it's numeric, search ID first, then payroll month
        if (isNumeric(search)) {
            // Search by ID first (exact or partial match)
            results = searchByField(employees, search, "id");
            if (!results.isEmpty()) {
                return results;
            }
            
            // If no ID match, try payroll month
            results = searchByField(employees, search, "payrollMonth");
            if (!results.isEmpty()) {
                return results;
            }
        }
        
        // Priority 2: If it looks like a date (contains - or numbers), try payroll month first
        if (search.contains("-") || search.matches(".*\\d{4}.*")) {
            results = searchByField(employees, search, "payrollMonth");
            if (!results.isEmpty()) {
                return results;
            }
        }
        
        // Priority 3: Search by name first (most common search)
        results = searchByField(employees, search, "name");
        if (!results.isEmpty()) {
            return results;
        }
        
        // Priority 4: Search by department
        results = searchByField(employees, search, "department");
        if (!results.isEmpty()) {
            return results;
        }
        
        // Priority 5: Search by job title
        results = searchByField(employees, search, "jobTitle");
        if (!results.isEmpty()) {
            return results;
        }
        
        // Priority 6: Search by payroll currency
        results = searchByField(employees, search, "payrollCurrency");
        if (!results.isEmpty()) {
            return results;
        }
        
        // If still no results, try comprehensive search (any field contains the text)
        return comprehensiveSearch(employees, search);
    }

    private List<Employee> searchByField(List<Employee> employees, String searchText, String field) {
        List<Employee> results = new ArrayList<>();
        
        for (Employee emp : employees) {
            boolean matches = false;
            
            switch (field.toLowerCase()) {
                case "id":
                    matches = String.valueOf(emp.getID()).toLowerCase().contains(searchText);
                    break;
                    
                case "name":
                    String name = emp.getNameENG();
                    matches = name != null && name.toLowerCase().contains(searchText);
                    break;
                    
                case "department":
                    String dept = emp.getDepartment();
                    matches = dept != null && dept.toLowerCase().contains(searchText);
                    break;
                    
                case "jobtitle":
                    String jobTitle = emp.getJobTitle();
                    matches = jobTitle != null && jobTitle.toLowerCase().contains(searchText);
                    break;
                    
                case "payrollcurrency":
                    String currency = emp.getPayrollCurrency();
                    matches = currency != null && currency.toLowerCase().contains(searchText);
                    break;
                    
                case "payrollmonth":
                    String month = emp.getPayrollMonth();
                    matches = month != null && month.toLowerCase().contains(searchText);
                    break;
            }
            
            if (matches) {
                results.add(emp);
            }
        }
        
        return results;
    }

    private List<Employee> comprehensiveSearch(List<Employee> employees, String searchText) {
        List<Employee> results = new ArrayList<>();
        
        for (Employee emp : employees) {
            // Check all fields for the search text
            if (matchesAnyField(emp, searchText)) {
                results.add(emp);
            }
        }
        
        return results;
    }

    private boolean matchesAnyField(Employee emp, String searchText) {
        // Convert all searchable fields to lowercase and check for contains
        String search = searchText.toLowerCase();
        
        // ID
        if (String.valueOf(emp.getID()).toLowerCase().contains(search)) {
            return true;
        }
        
        // Name
        if (emp.getNameENG() != null && emp.getNameENG().toLowerCase().contains(search)) {
            return true;
        }
        
        // Department
        if (emp.getDepartment() != null && emp.getDepartment().toLowerCase().contains(search)) {
            return true;
        }
        
        // Job Title
        if (emp.getJobTitle() != null && emp.getJobTitle().toLowerCase().contains(search)) {
            return true;
        }
        
        // Payroll Currency
        if (emp.getPayrollCurrency() != null && emp.getPayrollCurrency().toLowerCase().contains(search)) {
            return true;
        }
        
        // Payroll Month
        if (emp.getPayrollMonth() != null && emp.getPayrollMonth().toLowerCase().contains(search)) {
            return true;
        }
        
        return false;
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            // Check if it's a partial number (like "123" in "12345")
            return str.matches("\\d+");
        }
    }

    public void clearSearch() {
        if (searchBar != null) {
            searchBar.clear();
        }
        filteredEmployees = new ArrayList<>(allEmployees);
        employeePageIndex = 0;
        renderEmployeesPage();
    }

    private void updateSearchResultsDisplay() {
        if (searchBar != null && !searchBar.getText().trim().isEmpty()) {
            int totalEmployees = allEmployees.size();
            int filteredCount = filteredEmployees.size();
            
            if (filteredCount == 0) {
                noEmpLabel.setText("No employees found matching: \"" + searchBar.getText() + "\"");
                noEmpLabel.setVisible(true);
            } else {
                noEmpLabel.setVisible(false);
                // Optionally update payroll management label to show search results
                payrollManagement.setText("Search Results (" + filteredCount + " of " + totalEmployees + ")");
            }
        } else {
            noEmpLabel.setVisible(false);
            payrollManagement.setText("Payroll Management");
        }
    }

}