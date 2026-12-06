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

public class ReservationsController {

    @FXML
    private TableView<Reservation> reservationTable;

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

    @FXML
    private Label messageLabel;

    // Configures the reservation results table
    @FXML
    private void initialize() {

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

        loadReservations();
    }

    // Retrieves reservations from the backend
    private void loadReservations() {

        reservationTable.getItems().clear();

        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        ReservationVO vo = new ReservationVO();

        vo.setAction(
                Actions.ACTION_VIEW_RESERVATIONS);

        VO result =
                Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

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

    // Reloads the current user's reservations
    @FXML
    private void onRefreshClick() {

        loadReservations();
    }

    // Cancels the selected reservation
    @FXML
    private void onCancelClick() {

        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        Reservation selectedReservation =
                reservationTable.getSelectionModel()
                        .getSelectedItem();

        if (selectedReservation == null) {

            showError(
                    "Please select a reservation to cancel.");

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle(
                "Confirm Cancellation");

        confirmation.setHeaderText(
                "Cancel Selected Reservation");

        confirmation.setContentText(
                "Are you sure you want to cancel this reservation?");

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        ReservationVO vo = new ReservationVO();

        vo.setAction(
                Actions.ACTION_CANCEL_RESERVATION);

        vo.setReservationId(
                selectedReservation.getReservationId());

        VO result =
                Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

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

    // Opens the flight search screen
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

    // Returns to the dashboard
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

    // Clears the session and returns to the main menu
    @FXML
    private void onMainMenuClick() {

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

    // Displays an error message
    private void showError(String message) {

        messageLabel.setStyle(
                "-fx-text-fill: red;");

        messageLabel.setText(message);
    }
}
