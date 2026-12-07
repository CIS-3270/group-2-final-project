package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.facade.Facade;
import edu.gsu.cis3270.airline.model.Flight;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class AdminFlightController {

    @FXML
    private TextField flightNumberField, fromCityField, toCityField;

    @FXML
    private DatePicker departureDatePicker, arrivalDatePicker;

    @FXML
    private TextField departureTimeField, arrivalTimeField,
            capacityField, priceField;

    @FXML
    private Label messageLabel;

    @FXML
    private TableView<Flight> flightTable;

    @FXML
    private TableColumn<Flight, String>
            numberColumn, fromColumn, toColumn;

    @FXML
    private TableColumn<Flight, LocalDateTime>
            departureColumn, arrivalColumn;

    @FXML
    private TableColumn<Flight, Integer> capacityColumn;

    @FXML
    private TableColumn<Flight, Double> priceColumn;

    // Configures the table and loads existing flights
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

        flightTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldFlight, flight) -> {

                    if (flight != null && Session.isAdmin()) {
                        populateFields(flight);
                    }
                });

        loadFlights();
    }

    // Verifies administrator privileges
    private boolean checkAdmin() {

        if (!Session.isAdmin()) {

            showMessage(
                    "Access denied. Administrator privileges required.",
                    false);

            return false;
        }

        return true;
    }

    // Reuses the existing flight search backend
    private boolean loadFlights() {

        flightTable.getItems().clear();

        if (!checkAdmin()) {
            return false;
        }

        FlightSearchVO vo = new FlightSearchVO();

        vo.setAction(Actions.ACTION_SEARCH_FLIGHTS);

        VO result = Facade.getInstance().process(vo);

        if (result.isOperationResult()) {

            flightTable.getItems().addAll(vo.getFlights());
        }

        showMessage(
                result.getResponseMessage(),
                result.isOperationResult());

        return result.isOperationResult();
    }

    // Copies the selected flight into the form
    private void populateFields(Flight flight) {

        flightNumberField.setText(
                flight.getFlightNumber());

        fromCityField.setText(
                flight.getFromCity());

        toCityField.setText(
                flight.getToCity());

        departureDatePicker.setValue(
                flight.getDepartureTime().toLocalDate());

        departureTimeField.setText(
                flight.getDepartureTime()
                        .toLocalTime().toString());

        arrivalDatePicker.setValue(
                flight.getArrivalTime().toLocalDate());

        arrivalTimeField.setText(
                flight.getArrivalTime()
                        .toLocalTime().toString());

        capacityField.setText(
                String.valueOf(flight.getCapacity()));

        priceField.setText(
                String.valueOf(flight.getPrice()));
    }

    // Converts form information into a Flight object
    private Flight readFlight(int id) throws Exception {

        if (departureDatePicker.getValue() == null ||
                arrivalDatePicker.getValue() == null) {

            throw new Exception(
                    "Please select departure and arrival dates.");
        }

        LocalTime departure;
        LocalTime arrival;

        try {

            departure = LocalTime.parse(
                    departureTimeField.getText().trim());

            arrival = LocalTime.parse(
                    arrivalTimeField.getText().trim());

        } catch (DateTimeParseException e) {

            throw new Exception(
                    "Enter valid times in HH:mm format.");
        }

        int capacity;
        double price;

        try {

            capacity = Integer.parseInt(
                    capacityField.getText().trim());

        } catch (NumberFormatException e) {

            throw new Exception(
                    "Capacity must be a whole number.");
        }

        try {

            price = Double.parseDouble(
                    priceField.getText().trim());

        } catch (NumberFormatException e) {

            throw new Exception(
                    "Please enter a valid price.");
        }

        return new Flight(
                id,
                flightNumberField.getText().trim(),
                fromCityField.getText().trim(),
                toCityField.getText().trim(),
                LocalDateTime.of(
                        departureDatePicker.getValue(),
                        departure),
                LocalDateTime.of(
                        arrivalDatePicker.getValue(),
                        arrival),
                capacity,
                price
        );
    }

    // Adds a new flight
    @FXML
    private void onAddClick() {

        if (!checkAdmin()) {
            return;
        }

        try {

            AdminFlightVO vo = new AdminFlightVO();

            vo.setAction(Actions.ACTION_ADD_FLIGHT);

            vo.setFlight(readFlight(0));

            submit(vo);

        } catch (Exception e) {

            showMessage(e.getMessage(), false);
        }
    }

    // Updates the selected flight
    @FXML
    private void onUpdateClick() {

        if (!checkAdmin()) {
            return;
        }

        Flight selected =
                flightTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            showMessage(
                    "Please select a flight to update.",
                    false);

            return;
        }

        try {

            AdminFlightVO vo = new AdminFlightVO();

            vo.setAction(Actions.ACTION_UPDATE_FLIGHT);

            vo.setFlightId(selected.getFlightId());

            vo.setFlight(
                    readFlight(selected.getFlightId()));

            submit(vo);

        } catch (Exception e) {

            showMessage(e.getMessage(), false);
        }
    }

    // Deletes the selected flight after confirmation
    @FXML
    private void onDeleteClick() {

        if (!checkAdmin()) {
            return;
        }

        Flight selected =
                flightTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            showMessage(
                    "Please select a flight to delete.",
                    false);

            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setHeaderText(
                "Delete flight "
                        + selected.getFlightNumber() + "?");

        confirmation.setContentText(
                "Deleting this flight may permanently delete "
                        + "its associated reservations.");

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        AdminFlightVO vo = new AdminFlightVO();

        vo.setAction(Actions.ACTION_DELETE_FLIGHT);

        vo.setFlightId(selected.getFlightId());

        submit(vo);
    }

    // Sends administrator requests through the Facade
    private void submit(AdminFlightVO vo) {

        VO result = Facade.getInstance().process(vo);

        if (!result.isOperationResult()) {

            showMessage(
                    result.getResponseMessage(), false);

            return;
        }

        clearFields();

        if (loadFlights()) {

            showMessage(
                    result.getResponseMessage(), true);

        } else {

            showMessage(
                    result.getResponseMessage()
                            + " Table refresh failed.",
                    false);
        }
    }

    // Clears all form inputs
    private void clearFields() {

        flightTable.getSelectionModel().clearSelection();

        flightNumberField.clear();
        fromCityField.clear();
        toCityField.clear();

        departureDatePicker.setValue(null);
        arrivalDatePicker.setValue(null);

        departureTimeField.clear();
        arrivalTimeField.clear();

        capacityField.clear();
        priceField.clear();
    }

    @FXML
    private void onClearClick() {

        if (checkAdmin()) {

            clearFields();
            messageLabel.setText("");
        }
    }

    @FXML
    private void onRefreshClick() {

        if (checkAdmin()) {

            clearFields();
            loadFlights();
        }
    }

    @FXML
    private void onBackClick() {

        navigate("dashboard.fxml");
    }

    @FXML
    private void onMainMenuClick() {

        Session.logout();

        clearFields();

        flightTable.getItems().clear();

        navigate("menu.fxml");
    }

    private void navigate(String fxml) {

        try {

            SceneManager.switchScene(fxml);

        } catch (Exception e) {

            showMessage(
                    "Unable to open the requested screen.",
                    false);

            e.printStackTrace();
        }
    }

    // Displays success or error messages
    private void showMessage(String message, boolean success) {

        messageLabel.setStyle(
                success
                        ? "-fx-text-fill: green;"
                        : "-fx-text-fill: red;");

        messageLabel.setText(message);
    }
}