package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;
import edu.gsu.cis3270.airline.common.FlightSearchVO;
import edu.gsu.cis3270.airline.common.ReservationVO;
import edu.gsu.cis3270.airline.common.Session;
import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.facade.Facade;
import edu.gsu.cis3270.airline.model.Flight;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class FlightSearchController {

    @FXML
    private TextField fromCityField;

    @FXML
    private TextField toCityField;

    @FXML
    private DatePicker departureDatePicker;

    @FXML
    private TextField departureTimeField;

    @FXML
    private TableView<Flight> flightTable;

    @FXML
    private TableColumn<Flight, String> numberColumn;

    @FXML
    private TableColumn<Flight, String> fromColumn;

    @FXML
    private TableColumn<Flight, String> toColumn;

    @FXML
    private TableColumn<Flight, LocalDateTime> departureColumn;

    @FXML
    private TableColumn<Flight, LocalDateTime> arrivalColumn;

    @FXML
    private TableColumn<Flight, Integer> capacityColumn;

    @FXML
    private TableColumn<Flight, Double> priceColumn;

    @FXML
    private Label messageLabel;

    // Configures the flight results table
    @FXML
    private void initialize() {

        numberColumn.setCellValueFactory(
                new PropertyValueFactory<>("flightNumber"));

        fromColumn.setCellValueFactory(
                new PropertyValueFactory<>("fromCity"));

        toColumn.setCellValueFactory(
                new PropertyValueFactory<>("toCity"));

        departureColumn.setCellValueFactory(
                new PropertyValueFactory<>("departureTime"));

        arrivalColumn.setCellValueFactory(
                new PropertyValueFactory<>("arrivalTime"));

        capacityColumn.setCellValueFactory(
                new PropertyValueFactory<>("capacity"));

        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("price"));

        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        // Displays all flights when the screen first opens
        onSearchClick();
    }

    // Collects search criteria and retrieves matching flights
    @FXML
    private void onSearchClick() {

        if (!Session.isLoggedIn()) {

            flightTable.getItems().clear();
            showError("Please log in first.");
            return;
        }

        FlightSearchVO vo = new FlightSearchVO();

        vo.setAction(Actions.ACTION_SEARCH_FLIGHTS);

        vo.setFromCity(
                fromCityField.getText().trim());

        vo.setToCity(
                toCityField.getText().trim());

        vo.setDepartureDate(
                departureDatePicker.getValue());

        String time =
                departureTimeField.getText().trim();

        if (!time.isEmpty()) {

            try {

                vo.setDepartureTime(
                        LocalTime.parse(time));

            } catch (DateTimeParseException e) {

                showError(
                        "Enter a valid time in HH:mm format.");

                return;
            }
        }

        VO result = Facade.getInstance().process(vo);

        flightTable.getItems().clear();

        if (result.isOperationResult()) {

            flightTable.getItems().addAll(
                    vo.getFlights());

            messageLabel.setStyle(
                    "-fx-text-fill: green;");

            messageLabel.setText(
                    result.getResponseMessage());

        } else {

            showError(result.getResponseMessage());
        }
    }

    // Clears search criteria and retrieves all flights
    @FXML
    private void onClearClick() {

        fromCityField.clear();
        toCityField.clear();
        departureDatePicker.setValue(null);
        departureTimeField.clear();

        onSearchClick();
    }

    // Books the selected flight
    @FXML
    private void onBookClick() {

        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        Flight selectedFlight =
                flightTable.getSelectionModel()
                        .getSelectedItem();

        if (selectedFlight == null) {

            showError(
                    "Please select a flight to book.");

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Booking");

        confirmation.setHeaderText(
                "Book Flight "
                        + selectedFlight.getFlightNumber());

        confirmation.setContentText(
                "Are you sure you want to book this flight?");

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        ReservationVO vo = new ReservationVO();

        vo.setAction(Actions.ACTION_BOOK_FLIGHT);

        vo.setFlightId(
                selectedFlight.getFlightId());

        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            messageLabel.setStyle(
                    "-fx-text-fill: green;");

            messageLabel.setText(
                    result.getResponseMessage());

        } else {

            showError(
                    result.getResponseMessage());
        }
    }

    // Returns to the dashboard
    @FXML
    private void onBackClick() {

        try {

            SceneManager.switchScene("dashboard.fxml");

        } catch (Exception e) {

            showError("Unable to return to dashboard.");
        }
    }

    // Ends the current session and returns to the main menu
    @FXML
    private void onMainMenuClick() {

        Session.logout();

        flightTable.getItems().clear();

        try {

            SceneManager.switchScene("menu.fxml");

        } catch (Exception e) {

            showError("Unable to return to main menu.");
        }
    }

    // Displays an error message
    private void showError(String message) {

        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }
}
