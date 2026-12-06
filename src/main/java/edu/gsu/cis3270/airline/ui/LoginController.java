package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.Session;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;
import edu.gsu.cis3270.airline.model.User;
import edu.gsu.cis3270.airline.model.Customer;
import edu.gsu.cis3270.airline.model.Admin;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    // Authenticates the user using the entered credentials
    @FXML
    private void onLoginClick() {

        Session.logout();

        VO vo = new VO();

        vo.setAction(Actions.ACTION_LOGIN);
        vo.setUsername(usernameField.getText().trim());
        vo.setPassword(passwordField.getText());

        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            User user;

            // Creates an object based on the user's account role
            if ("ADMIN".equals(result.getRole())) {

                user = new Admin(
                        result.getUserId(),
                        vo.getUsername(),
                        result.getFirstName());

            } else if ("CUSTOMER".equals(result.getRole())) {

                user = new Customer(
                        result.getUserId(),
                        vo.getUsername(),
                        result.getFirstName());

            } else {

                messageLabel.setText("Invalid account role.");
                return;
            }

            // Stores the authenticated user in the session
            Session.setCurrentUser(user);

            passwordField.clear();

            try {

                SceneManager.switchScene("dashboard.fxml");

            } catch (Exception e) {

                Session.logout();

                messageLabel.setText(
                        "Unable to open the dashboard.");

                e.printStackTrace();
            }

        } else {

            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(result.getResponseMessage());
        }
    }

    // Opens the password recovery screen
    @FXML
    private void onForgotPasswordClick() {

        try {

            SceneManager.switchScene("recovery.fxml");

        } catch (Exception e) {

            messageLabel.setText(
                    "Unable to open password recovery.");
        }
    }

    // Returns to the main menu
    @FXML
    private void onBackClick() {

        try {

            SceneManager.switchScene("menu.fxml");

        } catch (Exception e) {

            messageLabel.setText(
                    "Unable to return to main menu.");
        }
    }
}