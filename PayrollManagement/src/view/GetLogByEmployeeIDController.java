package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class GetLogByEmployeeIDController {
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button confirmButton;

    @FXML
    private TextField setLogByEmpID;
    
    private Stage popupStage;
    private int empID;
    
    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public void setEmpID(int empID) {
        this.empID = empID;
    }

    public int getEmpID(){
        return empID;
    }
    
    @FXML
    private void handleCancelButton() {
        popupStage.close();
    }
    
    @FXML
    private void handleConfirmButton() {
        int empID = Integer.parseInt(setLogByEmpID.getText());
        setEmpID(empID);
        popupStage.close();
    }
    
    @FXML
    private void initialize() {
        cancelButton.setOnMouseEntered(e -> 
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));
        
        cancelButton.setOnMouseExited(e -> 
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));
        
        confirmButton.setOnMouseEntered(e -> 
            confirmButton.setStyle("-fx-background-color:  #1e8285ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        confirmButton.setOnMouseExited(e -> 
            confirmButton.setStyle("-fx-background-color:   #26a5a9; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
    
}