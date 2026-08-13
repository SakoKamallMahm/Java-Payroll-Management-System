package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class BackupPopupCompleteController {
    
    private Stage popupStage;

    @FXML
    private Button confirmButton;

    public void setPopupgStage(Stage popupStage){
        this.popupStage = popupStage;
    }

    @FXML
    private void handleConfirmButton(){
        popupStage.close();
    }

    @FXML
    private void initialize() {
        confirmButton.setOnMouseEntered(e -> 
            confirmButton.setStyle("-fx-background-color:  #12306dff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        confirmButton.setOnMouseExited(e -> 
            confirmButton.setStyle("-fx-background-color:  #1d3e81; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
    
}
