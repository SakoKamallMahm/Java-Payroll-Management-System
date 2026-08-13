package view;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import logic.CurrentMonth;
import logic.ManagerFacade;

public class ExportPopupController {

    private String currentMonth = CurrentMonth.getCurrentMonth();

    private ManagerFacade managerFacade;
    private Stage parentStage;
    @FXML
    private Label monthLabel;
    @FXML
    private Button cancelButton;
    @FXML
    private Button exportPDFButton;
    @FXML
    private Button exportEXCELButton;
    private Stage popupStage;
    private boolean isConfirmed = false;

    public void setPopupStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
    }

    public void setParentStage(Stage parentStage){
        this.parentStage = parentStage;
    }

    public boolean isConfirmed(){
        return isConfirmed;
    }

    @FXML
    private void handleCancelButton() {
        isConfirmed = false;
        popupStage.close();
    }
    
    public void setMonthLabel(){
        if (monthLabel != null && currentMonth != null) {
            monthLabel.setText("For " + currentMonth);
        } else {
            System.err.println("monthLabel or currentMonth is null");
            System.err.println("monthLabel: " + monthLabel);
            System.err.println("currentMonth: " + currentMonth);
        }
    }

    @FXML
    private boolean handleExportPDFButton() {
        popupStage.close();
        showExportPopup("PDF");
        return true;
    }

    @FXML
    private boolean handleExportEXCELButton(){
        popupStage.close();
        showExportPopup("Excel");
        return true;
    }

    private boolean showExportPopup(String formatType){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ExportPopupWait.fxml"));
            Parent root = loader.load();
            
            ExportPopupControllerWait controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Exporting");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(parentStage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);

            controller.setManagerFacade(managerFacade);
            controller.setPopupStage(popupStage);
            controller.setFormatType(formatType);
            controller.setParentStage(parentStage);
            controller.setMainStage(parentStage);
            
            popupStage.show();
            
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void initialize() {

        cancelButton.setOnMouseEntered(e -> 
            cancelButton.setStyle("-fx-background-color: #D0D0D0; -fx-background-radius: 8; -fx-border-color: #AAAAAA; -fx-border-radius: 8;"));
        
        cancelButton.setOnMouseExited(e -> 
            cancelButton.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8; -fx-border-color: #CCCCCC; -fx-border-radius: 8;"));
        
        exportEXCELButton.setOnMouseEntered(e -> 
            exportEXCELButton.setStyle("-fx-background-color: #be7e18ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        exportEXCELButton.setOnMouseExited(e -> 
            exportEXCELButton.setStyle("-fx-background-color:  #d9982f; -fx-background-radius: 8; -fx-text-fill: WHITE;"));

        exportPDFButton.setOnMouseEntered(e -> 
            exportPDFButton.setStyle("-fx-background-color: #be7e18ff; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
        
        exportPDFButton.setOnMouseExited(e -> 
            exportPDFButton.setStyle("-fx-background-color:  #d9982f; -fx-background-radius: 8; -fx-text-fill: WHITE;"));
    }

}
