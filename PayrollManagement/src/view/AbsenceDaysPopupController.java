package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import logic.Employee;

public class AbsenceDaysPopupController {
    @FXML
    private Label employeeNameLabel;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button addAbsenceButton;

    @FXML
    private Button removeAbsenceButton;
    
    private Stage PopupStage;
    private Employee employeeToMakeChangesTo;
    private MainUIController mainController;

    public void setDialogStage(Stage PopupStage) {
        this.PopupStage = PopupStage;
    }
    
    public void setEmployee(Employee employeeToMakeChangesTo) {
        this.employeeToMakeChangesTo = employeeToMakeChangesTo;
        if (employeeToMakeChangesTo != null) {
            employeeNameLabel.setText(employeeToMakeChangesTo.getNameENG() + " (ID: " + employeeToMakeChangesTo.getID() + ")");
        }
    }

    public void setMainController(MainUIController mainController){
        this.mainController = mainController;
    }

    public Employee getEmployeeToMakeChangesTo(){
        return employeeToMakeChangesTo;
    }

    @FXML
    private void handleCancelButton() {
        PopupStage.close();
    }
    
    @FXML
    private void handleRemoveAbsenceButton() {
        System.out.println("Remove Absence Handler Called");
        if(mainController != null && employeeToMakeChangesTo != null){
            System.out.println("if Statement Called");
            mainController.handleEditEmployee(employeeToMakeChangesTo.getID(), "Absence Days", "Remove Absence");
        }
        PopupStage.close();
    }

    @FXML
    private void handleAddAbsenceButton(){
        System.out.println("Add Absence Handler Called");
        if(mainController != null && employeeToMakeChangesTo != null){
            mainController.handleEditEmployee(employeeToMakeChangesTo.getID(), "Absence Days", "Add Absence");
        }
        PopupStage.close();
    }

    @FXML
    private void initialize() {
        cancelButton.setOnMouseEntered(e -> 
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));
        
        cancelButton.setOnMouseExited(e -> 
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));
        
        removeAbsenceButton.setOnMouseEntered(e -> 
            removeAbsenceButton.setStyle("-fx-background-color: #FF2222; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        removeAbsenceButton.setOnMouseExited(e -> 
            removeAbsenceButton.setStyle("-fx-background-color: #FF4444; -fx-background-radius: 8; -fx-text-fill: WHITE;"));

        addAbsenceButton.setOnMouseEntered(e -> 
            addAbsenceButton.setStyle("-fx-background-color: #4EE86E; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        addAbsenceButton.setOnMouseExited(e -> 
            addAbsenceButton.setStyle("-fx-background-color: #5eff8eff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
}
