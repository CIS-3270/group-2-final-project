package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.ReservationVO;
import edu.gsu.cis3270.airline.common.Session;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;
import edu.gsu.cis3270.airline.model.Reservation;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;

// JavaFX controller for reservations.fxml ("My Reservations" screen).
// Handles displaying the logged-in user's booked flights in a TableView,
// refreshing reservations, cancelling a selected reservation, and screen navigation.
public class ReservationsController {

    // TableView displaying one Reservation object per row (injected from reservations.fxml)
    @FXML
    private TableView<Reservation> reservationTable;

    // Each TableColumn's fx:id matches its declaration in reservations.fxml
    @FXML
    private TableColumn<Reservation, Integer>
            reservationIdColumn;

    @FXML
    private TableColumn<Reservation, String>
            flightNumberColumn;

    @FXML
    private TableColumn<Reservation, String>
            fromColumn;

    @FXML
    private TableColumn<Reservation, String>
            toColumn;

    @FXML
    private TableColumn<Reservation, LocalDateTime>
            departureColumn;

    @FXML
    private TableColumn<Reservation, LocalDateTime>
            arrivalColumn;

    @FXML
    private TableColumn<Reservation, Double>
            priceColumn;

    @FXML
    private TableColumn<Reservation, LocalDateTime>
            bookingDateColumn;

    // Status label used to display green success messages or red error messages
    @FXML
    private Label messageLabel;

    // Automatically called by JavaFX right after reservations.fxml is loaded.
    // Binds each table column to the corresponding Reservation / Flight getter and loads data.
    @FXML
    private void initialize() {

        // ReadOnlyObjectWrapper / ReadOnlyStringWrapper adapt plain Java getters
        // into JavaFX observable values so TableView can render each cell.
        // Flight columns read through the HAS-A association: reservation.getFlight().get...()
        reservationIdColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getReservationId()));

        flightNumberColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFlight()
                                .getFlightNumber()));

        fromColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFlight()
                                .getFromCity()));

        toColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFlight()
                                .getToCity()));

        departureColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getFlight()
                                .getDepartureTime()));

        arrivalColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getFlight()
                                .getArrivalTime()));

        priceColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getFlight()
                                .getPrice()));

        bookingDateColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getBookingDate()));

        // Fetch and display the logged-in user's reservations immediately on screen open
        loadReservations();
    }

    // Retrieves reservations from the backend and populates the TableView.
    // Flow: ReservationsController -> ReservationVO -> Facade -> BizLogic -> ReservationDB -> Azure MySQL
    private void loadReservations() {

        // Clear any previous rows so refreshing never duplicates table entries
        reservationTable.getItems().clear();

        // Ensure a user is logged in before requesting reservations
        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        // Build a ReservationVO requesting VIEW_RESERVATIONS (userId is read from Session in BizLogic)
        ReservationVO vo = new ReservationVO();

        vo.setAction(
                Actions.ACTION_VIEW_RESERVATIONS);

        // Process the request through the Facade singleton
        VO result =
                Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            // Populate the TableView with the ArrayList<Reservation> returned inside vo
            reservationTable.getItems().addAll(
                    vo.getReservations());

            messageLabel.setStyle(
                    "-fx-text-fill: green;");

            messageLabel.setText(
                    result.getResponseMessage());

        } else {

            showError(
                    result.getResponseMessage());
        }
    }

    // Event handler for the "Refresh Reservations" button — reloads live data from Azure MySQL
    @FXML
    private void onRefreshClick() {

        loadReservations();
    }

    // Event handler for the "Cancel Selected Reservation" button
    @FXML
    private void onCancelClick() {

        // Verify the user is still logged in
        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        // Retrieve whichever Reservation row is currently highlighted in the table
        Reservation selectedReservation =
                reservationTable.getSelectionModel()
                        .getSelectedItem();

        // Guard against clicking Cancel when no row is selected
        if (selectedReservation == null) {

            showError(
                    "Please select a reservation to cancel.");

            return;
        }

        // Display a confirmation dialog to prevent accidental cancellations
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle(
                "Confirm Cancellation");

        confirmation.setHeaderText(
                "Cancel Selected Reservation");

        confirmation.setContentText(
                "Are you sure you want to cancel this reservation?");

        // Abort if the user clicks Cancel or closes the dialog
        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        // Pack the cancellation request with the selected reservation's ID
        ReservationVO vo = new ReservationVO();

        vo.setAction(
                Actions.ACTION_CANCEL_RESERVATION);

        vo.setReservationId(
                selectedReservation.getReservationId());

        // Backend verifies session ownership (WHERE reservation_id = ? AND user_id = ?) before deleting
        VO result =
                Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            // Reload the table so the cancelled row immediately disappears, then show confirmation text
            loadReservations();

            messageLabel.setStyle(
                    "-fx-text-fill: green;");

            messageLabel.setText(
                    result.getResponseMessage());

        } else {

            showError(
                    result.getResponseMessage());
        }
    }

    // Event handler for the "Search Flights" button — switches to Member 2's flight search screen
    @FXML
    private void onSearchClick() {

        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        try {

            SceneManager.switchScene(
                    "flight-search.fxml");

        } catch (Exception e) {

            showError(
                    "Unable to open flight search.");
        }
    }

    // Event handler for the "Back to Dashboard" button — returns to the user dashboard
    @FXML
    private void onBackClick() {

        try {

            SceneManager.switchScene(
                    "dashboard.fxml");

        } catch (Exception e) {

            showError(
                    "Unable to return to dashboard.");
        }
    }

    // Event handler for "Logout / Main Menu" — clears session and table data before leaving
    @FXML
    private void onMainMenuClick() {

        // End the authenticated user session and clear table rows so the next user sees a clean state
        Session.logout();

        reservationTable.getItems().clear();

        try {

            SceneManager.switchScene(
                    "menu.fxml");

        } catch (Exception e) {

            showError(
                    "Unable to return to main menu.");
        }
    }

    // Helper method to display an error message in red text on messageLabel
    private void showError(String message) {

        messageLabel.setStyle(
                "-fx-text-fill: red;");

        messageLabel.setText(message);
    }
}
