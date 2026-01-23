package main.java;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main.java.repository.Repository;
import main.java.service.Service;
import main.java.domain.Journalist;
import controller.JournalistController;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        Service service = new Service(new Repository());
        for (Journalist journalist : service.getJournalists()) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/journalist.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(journalist.getName());
            ((JournalistController)loader.getController()).init(journalist, service);
            stage.show();
        }
    }

    public static void main(String[] args) { launch(args); }
}