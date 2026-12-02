package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void onLoginClick() {

        VO vo = new VO();

        vo.setAction(Actions.ACTION_LOGIN);
        vo.setUsername(usernameField.getText());
        vo.setPassword(passwordField.getText());

        VO result = Facade.getInstance().process(vo);

        passwordField.clear();

        if (result.isOperationResult()) {

            try {
                SceneManager.switchScene("success.fxml");
            } catch (Exception e) {
                messageLabel.setText("Unable to load next screen.");
                e.printStackTrace();
            }

        } else {
            messageLabel.setText(result.getResponseMessage());
        }
    }
}