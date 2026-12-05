package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.RegistrationVO;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField addressField;

    @FXML
    private TextField zipField;

    @FXML
    private TextField stateField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField ssnField;

    @FXML
    private ComboBox<String> securityQuestionBox;

    @FXML
    private TextField securityAnswerField;

    @FXML
    private Label messageLabel;

    // Populates the security question options
    @FXML
    private void initialize() {

        securityQuestionBox.getItems().addAll(
                "What is your favorite color?",
                "What is your favorite animal?",
                "What city were you born in?",
                "What is your favorite food?"
        );
    }

    // Collects registration information from the form
    @FXML
    private void onRegisterClick() {

        RegistrationVO vo = new RegistrationVO();

        vo.setAction(Actions.ACTION_REGISTER);

        vo.setFirstName(firstNameField.getText().trim());
        vo.setLastName(lastNameField.getText().trim());
        vo.setAddress(addressField.getText().trim());
        vo.setZip(zipField.getText().trim());
        vo.setState(stateField.getText().trim());
        vo.setUsername(usernameField.getText().trim());
        vo.setPassword(passwordField.getText());
        vo.setEmail(emailField.getText().trim());
        vo.setSsn(ssnField.getText().trim());

        String question = securityQuestionBox.getValue();

        if (question == null) {
            question = "";
        }

        vo.setSecurityQuestion(question);
        vo.setSecurityAnswer(
                securityAnswerField.getText().trim());

        // Sends the registration request to the facade
        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(result.getResponseMessage());

            clearFields();

        } else {

            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(result.getResponseMessage());
        }
    }

    // Clears the registration form after successful registration
    private void clearFields() {

        firstNameField.clear();
        lastNameField.clear();
        addressField.clear();
        zipField.clear();
        stateField.clear();
        usernameField.clear();
        passwordField.clear();
        emailField.clear();
        ssnField.clear();
        securityQuestionBox.setValue(null);
        securityAnswerField.clear();
    }

    // Opens the login screen
    @FXML
    private void onLoginClick() {

        try {

            SceneManager.switchScene("login.fxml");

        } catch (Exception e) {

            messageLabel.setText("Unable to open login screen.");
        }
    }

    // Returns to the main menu
    @FXML
    private void onBackClick() {

        try {

            SceneManager.switchScene("menu.fxml");

        } catch (Exception e) {

            messageLabel.setText("Unable to return to main menu.");
        }
    }
}