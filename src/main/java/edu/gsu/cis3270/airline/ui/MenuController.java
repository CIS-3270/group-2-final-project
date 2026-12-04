package edu.gsu.cis3270.airline.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MenuController {

    @FXML
    private Label messageLabel;

    // Opens the existing login screen
    @FXML
    private void onLoginClick() {

        try {
            SceneManager.switchScene("login.fxml");

        } catch (Exception e) {
            messageLabel.setText("Unable to open login screen.");
        }
    }

    // Registration will be connected when it is implemented
    @FXML
    private void onRegisterClick() {

        messageLabel.setText("Registration is not available yet.");
    }

    // Closes the application
    @FXML
    private void onExitClick() {

        Platform.exit();
    }
}