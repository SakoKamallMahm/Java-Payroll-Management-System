package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import logic.Employee;

public class ConfirmationDialogController {
    
    @FXML
    private Label employeeNameLabel;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button deleteButton;
    
    private Stage dialogStage;
    private boolean deleteConfirmed = false;
    private Employee employeeToDelete;
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    public void setEmployee(Employee employee) {
        this.employeeToDelete = employee;
        if (employee != null) {
            employeeNameLabel.setText(employee.getNameENG() + " (ID: " + employee.getID() + ")");
        }
    }
    
    public boolean isDeleteConfirmed() {
        return deleteConfirmed;
    }
    
    public Employee getEmployeeToDelete() {
        return employeeToDelete;
    }
    
    @FXML
    private void handleCancelButton() {
        deleteConfirmed = false;
        dialogStage.close();
    }
    
    @FXML
    private void handleDeleteButton() {
        deleteConfirmed = true;
        dialogStage.close();
    }
    
    @FXML
    private void initialize() {
        cancelButton.setOnMouseEntered(e -> 
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));
        
        cancelButton.setOnMouseExited(e -> 
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));
        
        deleteButton.setOnMouseEntered(e -> 
            deleteButton.setStyle("-fx-background-color: #FF2222; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        deleteButton.setOnMouseExited(e -> 
            deleteButton.setStyle("-fx-background-color: #FF4444; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
}