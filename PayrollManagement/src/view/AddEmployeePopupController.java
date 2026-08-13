package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import logic.ManagerFacade;

public class AddEmployeePopupController {
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button confirmButton;

    @FXML
    private TextField setDepartmentField;

    @FXML
    private TextField setNameENGField;

    @FXML
    private TextField setJobTitleField;

    @FXML
    private TextField setNationalityField;

    @FXML
    private TextField setBasicSalaryField;

    @FXML
    private TextField setAllowanceField;

    @FXML
    private Label warningLabel;
    
    private Stage popupStage;
    private boolean isConfirmed = false;
    private ManagerFacade managerFacade;
    
    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }
    
    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
    }

    public boolean isConfirmed() {
        return isConfirmed;
    }
    
    @FXML
    private void handleCancelButton() {
        isConfirmed = false;
        popupStage.close();
    }
    
    @FXML
    private void handleConfirmButton() {
        try{
            String department = setDepartmentField.getText();
            String nameENG = setNameENGField.getText();
            String jobTitle = setJobTitleField.getText();
            String nationality = setNationalityField.getText();
            Double basicSalary = Double.valueOf(setBasicSalaryField.getText());
            Double allowance = Double.valueOf(setAllowanceField.getText());
            managerFacade.addEmployee(department, nameENG, jobTitle, nationality, basicSalary, allowance);
        }
        catch(Exception e){
            e.printStackTrace();
            warningLabel.setVisible(true);
            return;
        }
        isConfirmed = true;
        popupStage.close();
    }
    
    @FXML
    private void initialize() {
        cancelButton.setOnMouseEntered(e -> 
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));
        
        cancelButton.setOnMouseExited(e -> 
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));
        
        confirmButton.setOnMouseEntered(e -> 
            confirmButton.setStyle("-fx-background-color: #3cdf75ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        confirmButton.setOnMouseExited(e -> 
            confirmButton.setStyle("-fx-background-color:  #44ff86ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
    
}