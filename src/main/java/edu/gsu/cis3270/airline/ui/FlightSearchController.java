package edu.gsu.cis3270.airline.ui;

import edu.gsu.cis3270.airline.common.Actions;          // action names such as SEARCH_FLIGHTS
import edu.gsu.cis3270.airline.common.FlightSearchVO;   // carries search criteria and results
import edu.gsu.cis3270.airline.common.ReservationVO;
import edu.gsu.cis3270.airline.common.Session;          // tracks the logged-in user
import edu.gsu.cis3270.airline.common.VO;               // parent class of all value objects
import edu.gsu.cis3270.airline.facade.Facade;           // single entry point to the business logic
import edu.gsu.cis3270.airline.model.Flight;            // one row of the results table

import javafx.fxml.FXML;                                  // marks fields/methods linked to the FXML file
import javafx.scene.control.*;                            // TextField, Label, TableView, DatePicker, etc.
import javafx.scene.control.cell.PropertyValueFactory;    // connects table columns to Flight getters

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;           // thrown when time text is not valid

// Controller for the Search Flights screen (flight-search.fxml).
// It reads the user's search criteria, sends them through the Facade,
// and shows the matching flights in a table.
public class FlightSearchController {

    // ----- Screen elements -----
    // @FXML tells JavaFX to connect each field to the element in
    // flight-search.fxml with the same fx:id when the screen loads.

    // Text box for the departure city
    @FXML
    private TextField fromCityField;

    // Text box for the destination city
    @FXML
    private TextField toCityField;

    // Calendar for choosing a departure date
    @FXML
    private DatePicker departureDatePicker;

    // Text box for the earliest departure time (HH:mm)
    @FXML
    private TextField departureTimeField;

    // Results table; each row displays one Flight object
    @FXML
    private TableView<Flight> flightTable;

    // Table columns. TableColumn<Flight, X> means "a column in a table of
    // Flights that displays a value of type X".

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

    // Integer and Double (wrapper classes) are used instead of int and
    // double because generic types like TableColumn require objects
    @FXML
    private TableColumn<Flight, Integer> capacityColumn;

    @FXML
    private TableColumn<Flight, Double> priceColumn;

    // Shows success messages (green) and errors (red)
    @FXML
    private Label messageLabel;

    // Configures the flight results table
    //
    // initialize() runs automatically once, right after the FXML is loaded
    // and all @FXML fields have been connected.
    @FXML
    private void initialize() {

        // PropertyValueFactory<>("flightNumber") tells the column to call
        // getFlightNumber() on each Flight to get the value for that cell.
        // The text must match the getter name (without "get", first letter
        // lowercase), so Flight's getter names must not change.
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

        // Session validation: only logged-in users may search.
        // If no one is logged in, show an error and stop here.
        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        // Displays all flights when the screen first opens
        // (all fields are blank, so every flight matches)
        onSearchClick();
    }

    // Collects search criteria and retrieves matching flights
    //
    // Event handler: runs when the "Search Flights" button is clicked
    // (onAction="#onSearchClick" in the FXML) or Enter is pressed.
    @FXML
    private void onSearchClick() {

        // Session validation: block searching if the user is not logged in
        if (!Session.isLoggedIn()) {

            flightTable.getItems().clear();
            showError("Please log in first.");
            return;
        }

        // Create a new value object to carry the search criteria
        FlightSearchVO vo = new FlightSearchVO();

        // The action tells BizLogic which operation to perform
        vo.setAction(Actions.ACTION_SEARCH_FLIGHTS);

        // Copy the city text from the screen; trim() removes extra spaces
        vo.setFromCity(
                fromCityField.getText().trim());

        vo.setToCity(
                toCityField.getText().trim());

        // getValue() returns the chosen LocalDate, or null if none was chosen
        vo.setDepartureDate(
                departureDatePicker.getValue());

        String time =
                departureTimeField.getText().trim();

        // The time is optional; only check it if the user typed something
        if (!time.isEmpty()) {

            try {

                // Convert text like "14:30" into a LocalTime object
                vo.setDepartureTime(
                        LocalTime.parse(time));

            } catch (DateTimeParseException e) {

                // Text such as "abc" cannot be converted to a time,
                // so show an error and stop without searching
                showError(
                        "Enter a valid time in HH:mm format.");

                return;
            }
        }

        // Send the request through the Facade, which passes it to BizLogic,
        // which calls FlightDB to query the database. The same VO comes back
        // with the results and a message filled in.
        VO result = Facade.getInstance().process(vo);

        // Remove any rows from the previous search
        flightTable.getItems().clear();

        // operationResult is true when the search ran without errors
        if (result.isOperationResult()) {

            // Show the matching flights in the table
            flightTable.getItems().addAll(
                    vo.getFlights());

            // Display a message such as "3 flight(s) found." in green
            messageLabel.setStyle(
                    "-fx-text-fill: green;");

            messageLabel.setText(
                    result.getResponseMessage());

        } else {

            // Display the error message (for example, a database error) in red
            showError(result.getResponseMessage());
        }
    }

    // Clears search criteria and retrieves all flights
    //
    // Event handler for the "Clear Search" button.
    @FXML
    private void onClearClick() {

        // Empty every search field
        fromCityField.clear();
        toCityField.clear();
        departureDatePicker.setValue(null);
        departureTimeField.clear();

        // Search again with blank criteria, which shows every flight
        onSearchClick();
    }

    // Books the selected flight (Member 3)
    // Event handler for the "Book Selected Flight" button in flight-search.fxml.
    // Flow: FlightSearchController -> ReservationVO -> Facade -> BizLogic -> ReservationDB -> Azure MySQL
    @FXML
    private void onBookClick() {

        // Verify a user session exists before attempting to book
        if (!Session.isLoggedIn()) {

            showError("Please log in first.");
            return;
        }

        // Read the Flight row currently highlighted in the search results TableView
        Flight selectedFlight =
                flightTable.getSelectionModel()
                        .getSelectedItem();

        // Guard against clicking Book when no flight row is selected
        if (selectedFlight == null) {

            showError(
                    "Please select a flight to book.");

            return;
        }

        // Show a JavaFX confirmation dialog so the customer cannot book accidentally
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Booking");

        confirmation.setHeaderText(
                "Book Flight "
                        + selectedFlight.getFlightNumber());

        confirmation.setContentText(
                "Are you sure you want to book this flight?");

        // Stop if the user clicks Cancel or closes the dialog (anything other than OK)
        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        // Pack the booking request into a ReservationVO (userId comes from Session on the backend)
        ReservationVO vo = new ReservationVO();

        vo.setAction(Actions.ACTION_BOOK_FLIGHT);

        vo.setFlightId(
                selectedFlight.getFlightId());

        // Send the request through the Facade singleton (polymorphically as a VO)
        VO result = Facade.getInstance().process(vo);

        // Display green feedback on success or red error feedback if any booking rule failed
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
    //
    // Event handler for the "Back to Dashboard" button.
    @FXML
    private void onBackClick() {

        try {

            // Load dashboard.fxml and display it in the same window
            SceneManager.switchScene("dashboard.fxml");

        } catch (Exception e) {

            // Loading a screen can fail (for example, a missing file),
            // so catch the error and show a message instead of crashing
            showError("Unable to return to dashboard.");
        }
    }

    // Ends the current session and returns to the main menu
    //
    // Event handler for the "Logout / Main Menu" button.
    @FXML
    private void onMainMenuClick() {

        // Log the user out so no one else can use their session
        Session.logout();

        // Remove the displayed flights
        flightTable.getItems().clear();

        try {

            SceneManager.switchScene("menu.fxml");

        } catch (Exception e) {

            showError("Unable to return to main menu.");
        }
    }

    // Displays an error message
    //
    // Helper method used throughout this class so every error is shown
    // the same way: red text in the message label.
    private void showError(String message) {

        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }
}
