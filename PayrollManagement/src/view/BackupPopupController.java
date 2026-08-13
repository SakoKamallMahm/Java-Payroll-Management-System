package view;

import java.io.IOException;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logic.ManagerFacade;

public class BackupPopupController {

    private ManagerFacade managerFacade;
    private Stage popupStage;
    private Stage parentStage;
    private boolean isConfirmed = false;
    private boolean dependenciesSet = false;

    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
        checkAndStartBackup();
    }

    public void setPopupgStage(Stage popupStage){
        this.popupStage = popupStage;
        checkAndStartBackup();
    }

    public void setParentStage(Stage parentStage){
        this.parentStage = parentStage;
        checkAndStartBackup();
    }

    private void checkAndStartBackup() {
        if (managerFacade != null && popupStage != null && parentStage != null && !dependenciesSet) {
            dependenciesSet = true;
            Platform.runLater(this::startBackUp);
        }
    }

    public boolean isConfirmed(){
        return isConfirmed;
    }

    private void startBackUp(){
        if (managerFacade == null) {
            System.err.println("Cannot start backup: ManagerFacade is null");
            popupStage.close();
            return;
        }

        Task<Boolean> backupTask = new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                return managerFacade.backupDatabase();
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    boolean result = getValue();
                    if (result) {
                        isConfirmed = true;
                        popupStage.close();
                        showBackupPopupComplete();
                    } else {
                        popupStage.close();
                        System.err.println("Backup completed but returned false");
                    }
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    popupStage.close();
                    System.err.println("Backup failed: " + getException().getMessage());
                    getException().printStackTrace();
                });
            }
        };
        
        Thread backupThread = new Thread(backupTask);
        backupThread.setDaemon(true);
        backupThread.start();
    }

    private void showBackupPopupComplete(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("BackupPopupComplete.fxml"));
            Parent root = loader.load();
            
            BackupPopupCompleteController controller = loader.getController();
            
            Stage completeStage = new Stage();
            completeStage.setTitle("Backup Complete");
            completeStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            completeStage.initOwner(parentStage);
            completeStage.setResizable(false);
            
            completeStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            
            Scene scene = new Scene(root);
            
            root.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.THREE_PASS_BOX, 
                javafx.scene.paint.Color.rgb(0, 0, 0, 0.3), 
                10, 0, 0, 5));
            
            completeStage.setScene(scene);
            
            controller.setPopupgStage(completeStage);
            
            completeStage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}