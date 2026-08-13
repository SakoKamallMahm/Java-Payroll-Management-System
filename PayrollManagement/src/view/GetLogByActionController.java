package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class GetLogByActionController {
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Button confirmButton;

    @FXML
    private TextField setLogByAction;
    
    private Stage popupStage;
    private String action;
    
    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public void setUser(String action) {
        this.action = action;
    }

    public String getAction(){
        return action;
    }
    
    @FXML
    private void handleCancelButton() {
        popupStage.close();
    }
    
    @FXML
    private void handleConfirmButton() {
        String action = setLogByAction.getText();
        setUser(action);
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