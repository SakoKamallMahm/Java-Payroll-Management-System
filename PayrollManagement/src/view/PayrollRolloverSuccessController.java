package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import logic.CurrentMonth;

public class PayrollRolloverSuccessController {

    private String currentMonth = CurrentMonth.getCurrentMonth();

    private Stage popupStage;

    @FXML
    private Button okayButton;

    @FXML
    private Label successLabel;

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
        
        successLabel.setText("Payroll Rollover Success");
        monthLabel.setText("For" + currentMonth);

        okayButton.setOnMouseEntered(_ -> 
            okayButton.setStyle("-fx-background-color:  #157174ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        okayButton.setOnMouseExited(_ -> 
            okayButton.setStyle("-fx-background-color: #218589; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }

}
