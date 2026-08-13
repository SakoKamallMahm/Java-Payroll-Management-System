package view;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import logic.Manager;
import logic.ManagerFacade;

public class LoginPageController {
    private ManagerFacade managerFacade;
    private Manager manager;
    private Stage stage;

    public void setManagerFacade(ManagerFacade managerFacade){
        this.managerFacade = managerFacade;
    }

    public void setManager(Manager manager){
        this.manager = manager;
    }

    public void setStage(Stage stage){
        this.stage = stage;
    }

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label loginStatus;

    @FXML
    private void handleLoginButton() throws IOException{
        String username = usernameField.getText();
        String password = passwordField.getText();

        String hashedPassword = manager.hashPassword(password);

        boolean success = managerFacade.login(username, hashedPassword);

        if(success){
            switchToSceneMain();
        }
        else{
            loginStatus.setText("Username or Password was incorrect!");
            passwordField.setText(null);
        }
    }

    private void loadScene(String fxmlFile, String sceneTitle) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Parent root = loader.load();

        Object controller = loader.getController();

        if(controller instanceof LoginPageController loginController) {
            loginController.setStage(stage);
            loginController.setManager(manager);
            loginController.setManagerFacade(managerFacade);
        } else if(controller instanceof MainUIController mainUIController) {
            mainUIController.setStage(stage);
            mainUIController.setManager(manager);
            mainUIController.setManagerFacade(managerFacade);
        }

        Scene scene = new Scene(root);
        stage.setTitle(sceneTitle);
        stage.setScene(scene);
        stage.show();
    }

    public void switchToSceneLogin() throws IOException{
        loadScene("LoginPage.fxml", "Penjwen Group Payroll");
    }

    private void switchToSceneMain() throws IOException{
        loadScene("MainUI.fxml", "Penjwen Group Payroll");
    }
}
