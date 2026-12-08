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
    @FXML
    private void onSearchClick() {

        if (!Session.isLoggedIn()) {

            messageLabel.setText("Please log in first.");
            return;
        }

        try {

            SceneManager.switchScene("flight-search.fxml");

        } catch (Exception e) {

            messageLabel.setText(
                    "Unable to open flight search.");

            e.printStackTrace();
        }
    }

    // Opens the current user's reservations screen (Member 3)
    // Event handler for the "My Reservations" button in dashboard.fxml.
    @FXML
    private void onReservationsClick() {

        // Ensure an authenticated session exists before switching scenes
        if (!Session.isLoggedIn()) {

            messageLabel.setText("Please log in first.");
            return;
        }

        try {

            // Load reservations.fxml and automatically run ReservationsController.initialize()
            SceneManager.switchScene("reservations.fxml");

        } catch (Exception e) {

            // Show a friendly error message instead of crashing if the FXML fails to load
            messageLabel.setText(
                    "Unable to open reservations.");

            e.printStackTrace();
        }
    }

    // Opens the administrator flight management screen
    @FXML
    private void onAdminClick() {

        if (!Session.isAdmin()) {

            messageLabel.setText("Access denied.");
            return;
        }

        try {

            SceneManager.switchScene("admin-flights.fxml");

        } catch (Exception e) {

            messageLabel.setText(
                    "Unable to open flight management.");

            e.printStackTrace();
        }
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