package view;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class GetLogsByBetweenDatesController {

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    @FXML
    private DatePicker earliestDatePicker;

    @FXML
    private DatePicker latestDatePicker;

    private Stage popupStage;
    private LocalDate date1;
    private LocalDate date2;

    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public String getDate1() {
        return date1 != null ? date1.toString() : null;
    }

    public String getDate2() {
        return date2 != null ? date2.toString() : null;
    }

    @FXML
    private void handleCancelButton() {
        popupStage.close();
    }

    @FXML
    private void handleConfirmButton() {
        if (earliestDatePicker.getValue() != null) {
            date1 = earliestDatePicker.getValue();
        }
        if (latestDatePicker.getValue() != null) {
            date2 = latestDatePicker.getValue();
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
            confirmButton.setStyle("-fx-background-color:  #1e8285ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));

        confirmButton.setOnMouseExited(e ->
            confirmButton.setStyle("-fx-background-color:   #26a5a9; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }
}
