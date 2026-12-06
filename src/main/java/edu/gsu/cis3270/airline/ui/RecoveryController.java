package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.RecoveryVO;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RecoveryController {

    @FXML
    private TextField usernameField;

    @FXML
    private Label securityQuestionLabel;

    @FXML
    private TextField securityAnswerField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private Button resetButton;

    @FXML
    private Label messageLabel;

    // Disables password reset until a security question is retrieved
    @FXML
    private void initialize() {

        securityAnswerField.setDisable(true);
        newPasswordField.setDisable(true);
        resetButton.setDisable(true);

        // Requires a new question when the username changes
        usernameField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    securityQuestionLabel.setText("");
                    securityAnswerField.clear();
                    newPasswordField.clear();

                    securityAnswerField.setDisable(true);
                    newPasswordField.setDisable(true);
                    resetButton.setDisable(true);
                });
    }

    // Retrieves the security question for the entered username
    @FXML
    private void onGetQuestionClick() {

        RecoveryVO vo = new RecoveryVO();

        vo.setAction(Actions.ACTION_GET_QUESTION);
        vo.setUsername(usernameField.getText().trim());

        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            securityQuestionLabel.setText(
                    vo.getSecurityQuestion());

            securityAnswerField.setDisable(false);
            newPasswordField.setDisable(false);
            resetButton.setDisable(false);

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(result.getResponseMessage());

        } else {

            securityQuestionLabel.setText("");

            securityAnswerField.setDisable(true);
            newPasswordField.setDisable(true);
            resetButton.setDisable(true);

            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(result.getResponseMessage());
        }
    }

    // Submits the security answer and new password
    @FXML
    private void onResetPasswordClick() {

        RecoveryVO vo = new RecoveryVO();

        vo.setAction(Actions.ACTION_RESET_PASSWORD);

        vo.setUsername(usernameField.getText().trim());
        vo.setSecurityAnswer(
                securityAnswerField.getText().trim());

        vo.setPassword(newPasswordField.getText());

        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(result.getResponseMessage());

            securityAnswerField.clear();
            newPasswordField.clear();

            securityAnswerField.setDisable(true);
            newPasswordField.setDisable(true);
            resetButton.setDisable(true);

        } else {

            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(result.getResponseMessage());
        }
    }

    // Returns to the login screen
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