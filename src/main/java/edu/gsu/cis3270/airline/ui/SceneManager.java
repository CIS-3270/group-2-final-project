package edu.gsu.cis3270.airline.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SceneManager {

    private static Stage stage;

    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void switchScene(String fxml) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                SceneManager.class.getResource(
                        "/edu/gsu/cis3270/airline/fxml/" + fxml
                )
        );

        Scene scene = new Scene(loader.load(), 600, 450);

        stage.setScene(scene);
        stage.centerOnScreen();
    }
}