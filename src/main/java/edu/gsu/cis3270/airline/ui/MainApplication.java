package edu.gsu.cis3270.airline.ui;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        SceneManager.setStage(stage);

        stage.setTitle("Airline Reservation System");
        stage.setResizable(false);

        SceneManager.switchScene("login.fxml");

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}