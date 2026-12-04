package edu.gsu.cis3270.airline.ui;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        SceneManager.setStage(stage);

        stage.setTitle("Airline Reservation System");
        stage.setResizable(false);

        // Display the splash screen when the application starts
        SceneManager.switchScene("splash.fxml");

        stage.show();

        // Wait two seconds before displaying the main menu
        PauseTransition pause =
                new PauseTransition(Duration.seconds(2));

        pause.setOnFinished(event -> {

            try {
                SceneManager.switchScene("menu.fxml");

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        pause.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}