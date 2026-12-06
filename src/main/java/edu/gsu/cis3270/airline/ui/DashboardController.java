package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Session;
import edu.gsu.cis3270.airline.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button adminButton;

    @FXML
    private Button searchButton;

    @FXML
    private Button reservationsButton;

    // Displays information about the currently logged-in user
    @FXML
    private void initialize() {

        User user = Session.getCurrentUser();

        if (user == null) {

            welcomeLabel.setText("Please log in.");

            searchButton.setDisable(true);
            reservationsButton.setDisable(true);

            adminButton.setVisible(false);
            adminButton.setManaged(false);

            return;
        }

        welcomeLabel.setText(
                "Welcome, " + user.getFirstName() + "!");

        roleLabel.setText(
                "Account Type: " + user.getRole());

        // Only administrators can see the Manage Flights button
        adminButton.setVisible(Session.isAdmin());
        adminButton.setManaged(Session.isAdmin());
    }

    // Opens the flight search screen
    //
    // Event handler for the dashboard's "Search Flights" button.
    @FXML
    private void onSearchClick() {

        // Session validation: only logged-in users can open flight search
        if (!Session.isLoggedIn()) {

            messageLabel.setText("Please log in first.");
            return;
        }

        try {

            // Load flight-search.fxml and display it in the same window
            SceneManager.switchScene("flight-search.fxml");

        } catch (Exception e) {

            // Show a message instead of crashing if the screen can't load,
            // and print the error details to the console for debugging
            messageLabel.setText(
                    "Unable to open flight search.");

            e.printStackTrace();
        }
    }

    // Opens the current user's reservations screen
    @FXML
    private void onReservationsClick() {

        if (!Session.isLoggedIn()) {

            messageLabel.setText(
                    "Please log in first.");

            return;
        }

        try {

            SceneManager.switchScene(
                    "reservations.fxml");

        } catch (Exception e) {

            messageLabel.setText(
                    "Unable to open reservations.");

            e.printStackTrace();
        }
    }

    // Administrator functionality will be integrated by Member 4
    @FXML
    private void onAdminClick() {

        if (!Session.isAdmin()) {

            messageLabel.setText("Access denied.");
            return;
        }

        messageLabel.setText(
                "Flight management is coming soon.");
    }

    // Ends the session and returns to the main menu
    @FXML
    private void onLogoutClick() {

        Session.logout();

        try {

            SceneManager.switchScene("menu.fxml");

        } catch (Exception e) {

            searchButton.setDisable(true);
            reservationsButton.setDisable(true);
            adminButton.setDisable(true);

            messageLabel.setText(
                    "Unable to return to main menu.");
        }
    }
}