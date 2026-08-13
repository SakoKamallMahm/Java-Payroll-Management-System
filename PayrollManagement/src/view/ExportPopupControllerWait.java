package view;

import java.io.IOException;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logic.ManagerFacade;

public class ExportPopupControllerWait {

    private ManagerFacade managerFacade;
    private String formatType;
    private boolean dependenciesSet = false;
    private Stage popupStage;
    private Stage parentStage;
    private Stage mainStage;
    private boolean isConfirmed = false;

    public void setPopupStage(Stage popupStage) {
        this.popupStage = popupStage;
    }

    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
    }

    public void setFormatType(String formatType){
        this.formatType = formatType;
    }

    public void setParentStage(Stage parentStage){
        this.parentStage = parentStage;
        checkAndStartExport();
    }

    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    public boolean isConfirmed(){
        return isConfirmed;
    }

    private void checkAndStartExport() {
        if (managerFacade != null && popupStage != null && parentStage != null && !dependenciesSet) {
            dependenciesSet = true;
            Platform.runLater(this::startExport);
        }
    }

    private void startExport(){
        if (managerFacade == null) {
            System.err.println("Cannot start Export: ManagerFacade is null");
            popupStage.close();
            return;
        }

        Task<Boolean> backupTask = new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                return managerFacade.exportPayroll(formatType);
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    boolean result = getValue();
                    if (result) {
                        isConfirmed = true;
                        popupStage.close();
                        showExportSuccessPopup();
                    } else {
                        popupStage.close();
                        System.err.println("Export completed but returned false");
                    }
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    popupStage.close();
                    System.err.println("Export failed: " + getException().getMessage());
                    getException().printStackTrace();
                });
            }
        };
        
        Thread backupThread = new Thread(backupTask);
        backupThread.setDaemon(true);
        backupThread.start();
    }

    private boolean showExportSuccessPopup(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ExportPopupComplete.fxml"));
            Parent root = loader.load();
            
            ExportPopupCompleteController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Export Success");
            popupStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            popupStage.initOwner(mainStage);
            popupStage.setResizable(false);
            
            popupStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            popupStage.setScene(scene);
            
            controller.setPopupStage(popupStage);
            
            popupStage.showAndWait();
            
            return controller.isConfirmed();
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
}