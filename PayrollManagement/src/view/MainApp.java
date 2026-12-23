package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logic.DatabaseInitializer;
import logic.Manager;
import logic.ManagerFacade;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        DatabaseInitializer.initialize();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml"));
        Parent root = loader.load();

        LoginPageController controller = loader.getController();

        controller.setManagerFacade(new ManagerFacade());
        controller.setManager(new Manager());
        controller.setStage(primaryStage);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Penjwen Group Payroll");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
