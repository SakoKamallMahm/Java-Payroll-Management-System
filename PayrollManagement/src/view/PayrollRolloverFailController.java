package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import logic.CurrentMonth;

public class PayrollRolloverFailController {

    private String currentMonth = CurrentMonth.getCurrentMonth();

    private Stage popupStage;

    @FXML
    private Button okayButton;

    @FXML
    private Label failLabel;

    @FXML
    private Label monthLabel;

    private boolean isConfirmed;

    public void setPopupgStage(Stage popupStage){
        this.popupStage = popupStage;
    }

    public boolean isConfirmed(){
        return isConfirmed;
    }

    @FXML
    private void handleOkayButton(){
        isConfirmed =  true;
        popupStage.close();
    }

    @FXML
    private void initialize() {

        failLabel.setText("Payroll Month Already Exists");
        monthLabel.setText("For " + currentMonth);

        okayButton.setOnMouseEntered(e -> 
            okayButton.setStyle("-fx-background-color:   #7d1616ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        okayButton.setOnMouseExited(e -> 
            okayButton.setStyle("-fx-background-color:  #962424; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }

}
