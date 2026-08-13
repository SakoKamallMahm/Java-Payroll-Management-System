package view;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class GetLogByDateController {

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    @FXML
    private DatePicker getDate;

    private Stage popupStage;
    private LocalDate date;

    public void setPopupgStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public String getDate() {
        return date != null ? date.toString() : null;
    }

    @FXML
    private void handleCancelButton() {
        popupStage.close();
    }

    @FXML
    private void handleConfirmButton() {
        if (getDate.getValue() != null) {
            date = getDate.getValue();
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
