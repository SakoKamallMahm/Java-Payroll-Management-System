package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class SearchPayrollMonthController {

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    @FXML
    private DatePicker getPayrollMonth;

    private Stage popupStage;
    private String formattedDate;

    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public String getPayrollMonth() {
        return formattedDate;
    }

    @FXML
    private void handleCancelButton() {
        popupStage.close();
    }

    @FXML
    private void handleConfirmButton() {
        if (getPayrollMonth.getValue() != null) {
            LocalDate selectedDate = getPayrollMonth.getValue(); // full date
            formattedDate = selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM")); // month for DB
        }
        popupStage.close();
    }

    @FXML
    private void initialize() {
        cancelButton.setOnMouseEntered(e ->
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));

        cancelButton.setOnMouseExited(e ->
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));

        confirmButton.setOnMouseEntered(e ->
            confirmButton.setStyle("-fx-background-color:  #862518ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));

        confirmButton.setOnMouseExited(e ->
            confirmButton.setStyle("-fx-background-color:   #a83527; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
}
