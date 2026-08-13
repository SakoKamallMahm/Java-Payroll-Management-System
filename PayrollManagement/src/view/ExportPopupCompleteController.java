package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class ExportPopupCompleteController {
    
    private Stage popupStage;

    private boolean isConfirmed;

    @FXML
    private Button confirmButton;

    public void setPopupStage(Stage popupStage){
        this.popupStage = popupStage;
    }

    public boolean isConfirmed(){
        return isConfirmed;
    }

    @FXML
    private void handleConfirmButton(){
        isConfirmed = true;
        popupStage.close();
    }

    @FXML
    private void initialize() {
        confirmButton.setOnMouseEntered(e -> 
            confirmButton.setStyle("-fx-background-color:  #be7e18ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        confirmButton.setOnMouseExited(e -> 
            confirmButton.setStyle("-fx-background-color:  #d9982f; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
    
}
