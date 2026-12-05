package edu.gsu.cis3270.airline.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MenuController {

    @FXML
    private Label messageLabel;

    // Opens the login screen
    @FXML
    private void onLoginClick() {

        try {
            SceneManager.switchScene("login.fxml");

        } catch (Exception e) {
            messageLabel.setText("Unable to open login screen.");
        }
    }

    // Opens the customer registration screen
    @FXML
    private void onRegisterClick() {

        try {
            SceneManager.switchScene("register.fxml");

        } catch (Exception e) {
            messageLabel.setText("Unable to open registration screen.");
        }
    }

    // Closes the application
    @FXML
    private void onExitClick() {

        Platform.exit();
    }
}