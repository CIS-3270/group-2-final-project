package edu.gsu.cis3270.airline.bizlogic;
import edu.gsu.cis3270.airline.common.AdminFlightVO;
import edu.gsu.cis3270.airline.model.Flight;
import edu.gsu.cis3270.airline.db.AdminFlightDB;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.db.DBUtil;
import edu.gsu.cis3270.airline.db.FlightDB;   // runs the flight search query
import edu.gsu.cis3270.airline.db.ReservationDB;

import java.sql.SQLException;

public class BizLogic implements Processable {

    @Override
    public VO process(VO vo) throws Exception {

        if (Actions.ACTION_LOGIN.equals(vo.getAction())) {

            if (vo.getUsername().isBlank() ||
                    vo.getPassword().isBlank()) {

                throw new Exception(
                        "Please enter your username and password.");
            }

            if (!DBUtil.authenticateUser(vo)) {

                throw new Exception(
                        "Invalid username or password.");
            }

            vo.setOperationResult(true);
            vo.setResponseMessage("Login successful!");

        } else if (Actions.ACTION_REGISTER.equals(vo.getAction())) {

            register((RegistrationVO) vo);

        } else if (Actions.ACTION_GET_QUESTION.equals(vo.getAction())) {

            getSecurityQuestion((RecoveryVO) vo);

        } else if (Actions.ACTION_RESET_PASSWORD.equals(vo.getAction())) {

            resetPassword((RecoveryVO) vo);

        } else if (Actions.ACTION_SEARCH_FLIGHTS.equals(vo.getAction())) {

            // Flight search: the VO received here is really a FlightSearchVO,
            // so cast it back to reach the search fields (fromCity, flights, etc.)
            searchFlights((FlightSearchVO) vo);

        } else if (
                Actions.ACTION_BOOK_FLIGHT.equals(vo.getAction())) {

            bookFlight((ReservationVO) vo);

        } else if (
                Actions.ACTION_VIEW_RESERVATIONS.equals(vo.getAction())) {

            viewReservations((ReservationVO) vo);

        } else if (
                Actions.ACTION_CANCEL_RESERVATION.equals(vo.getAction())) {

            cancelReservation((ReservationVO) vo);

        } else if (
                Actions.ACTION_ADD_FLIGHT.equals(vo.getAction())) {

            addFlight((AdminFlightVO) vo);

        } else if (
                Actions.ACTION_UPDATE_FLIGHT.equals(vo.getAction())) {

            updateFlight((AdminFlightVO) vo);

        } else if (
                Actions.ACTION_DELETE_FLIGHT.equals(vo.getAction())) {

            deleteFlight((AdminFlightVO) vo);

        } else {

            throw new Exception("Unsupported action.");
        }

        return vo;
    }

    // Validates and registers a new customer
    private void register(RegistrationVO vo) throws Exception {

        if (vo.getFirstName().isBlank() ||
                vo.getLastName().isBlank() ||
                vo.getAddress().isBlank() ||
                vo.getZip().isBlank() ||
                vo.getState().isBlank() ||
                vo.getUsername().isBlank() ||
                vo.getPassword().isBlank() ||
                vo.getEmail().isBlank() ||
                vo.getSsn().isBlank() ||
                vo.getSecurityQuestion().isBlank() ||
                vo.getSecurityAnswer().isBlank()) {

            throw new Exception("Please complete all fields.");
        }

        if (vo.getPassword().length() < 6) {

            throw new Exception(
                    "Password must contain at least 6 characters.");
        }

        if (!vo.getEmail().contains("@")) {

            throw new Exception(
                    "Please enter a valid email address.");
        }

        if (!vo.getZip().matches("[0-9]{5}")) {

            throw new Exception(
                    "ZIP code must contain 5 digits.");
        }

        if (!vo.getSsn().matches("[0-9]{9}")) {

            throw new Exception(
                    "SSN must contain 9 digits.");
        }

        try {

            DBUtil.registerUser(vo);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                throw new Exception(
                        "A unique account field already exists.");
            }

            throw e;
        }

        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Registration successful! You can now log in.");
    }

    // Retrieves the security question for a username
    private void getSecurityQuestion(RecoveryVO vo)
            throws Exception {

        if (vo.getUsername().isBlank()) {

            throw new Exception(
                    "Please enter your username.");
        }

        String question =
                DBUtil.getSecurityQuestion(vo.getUsername());

        if (question == null || question.isBlank()) {

            throw new Exception(
                    "No recovery question found.");
        }

        vo.setSecurityQuestion(question);
        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Please answer your security question.");
    }

    // Validates information before resetting the password
    private void resetPassword(RecoveryVO vo)
            throws Exception {

        if (vo.getUsername().isBlank() ||
                vo.getSecurityAnswer().isBlank() ||
                vo.getPassword().isBlank()) {

            throw new Exception(
                    "Please complete all fields.");
        }

        if (vo.getPassword().length() < 6) {

            throw new Exception(
                    "Password must contain at least 6 characters.");
        }

        if (!DBUtil.resetPassword(vo)) {

            throw new Exception(
                    "Incorrect security answer or password not updated.");
        }

        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Password successfully reset!");
    }

    // Searches for flights using the provided criteria
    //
    // "throws Exception": any problem is thrown to the Facade, which catches
    // it and returns the message to the screen with operationResult = false.
    private void searchFlights(FlightSearchVO vo)
            throws Exception {

        // Session validation on the server side: even if a screen skipped its
        // own check, searching is still blocked for users who are not logged in
        if (!Session.isLoggedIn()) {

            throw new Exception("Please log in first.");
        }

        // Ask FlightDB to query the database and store the results in the VO
        vo.setFlights(FlightDB.searchFlights(vo));

        // The search ran successfully (even if it found nothing)
        vo.setOperationResult(true);

        // Choose the message shown under the results table
        if (vo.getFlights().isEmpty()) {

            vo.setResponseMessage(
                    "No matching flights found.");

        } else {

            // size() returns how many flights are in the list
            vo.setResponseMessage(
                    vo.getFlights().size()
                            + " flight(s) found.");
        }
    }

    // Validates and creates a flight reservation
    private void bookFlight(ReservationVO vo)
            throws Exception {

        if (!Session.isLoggedIn()) {

            throw new Exception(
                    "Please log in first.");
        }

        if (vo.getFlightId() <= 0) {

            throw new Exception(
                    "Please select a valid flight.");
        }

        int userId =
                Session.getCurrentUser().getUserId();

        ReservationDB.bookFlight(
                userId, vo.getFlightId());

        vo.setOperationResult(true);

        vo.setResponseMessage(
                "Flight booked successfully!");
    }

    // Retrieves reservations belonging to the current user
    private void viewReservations(ReservationVO vo)
            throws Exception {

        if (!Session.isLoggedIn()) {

            throw new Exception(
                    "Please log in first.");
        }

        int userId =
                Session.getCurrentUser().getUserId();

        vo.setReservations(
                ReservationDB.getReservations(userId));

        vo.setOperationResult(true);

        if (vo.getReservations().isEmpty()) {

            vo.setResponseMessage(
                    "You have no reservations.");

        } else {

            vo.setResponseMessage(
                    vo.getReservations().size()
                            + " reservation(s) found.");
        }
    }

    // Cancels a reservation belonging to the current user
    private void cancelReservation(ReservationVO vo)
            throws Exception {

        if (!Session.isLoggedIn()) {

            throw new Exception(
                    "Please log in first.");
        }

        if (vo.getReservationId() <= 0) {

            throw new Exception(
                    "Please select a valid reservation.");
        }

        int userId =
                Session.getCurrentUser().getUserId();

        boolean cancelled =
                ReservationDB.cancelReservation(
                        vo.getReservationId(), userId);

        if (!cancelled) {

            throw new Exception(
                    "Reservation not found or access denied.");
        }

        vo.setOperationResult(true);

        vo.setResponseMessage(
                "Reservation cancelled successfully!");
    }


    // Verifies administrator privileges
    private void checkAdmin() throws Exception {
        if (!Session.isAdmin()) {
            throw new Exception(
                    "Access denied. Administrator privileges required.");
        }
    }

    // Validates flight information
    private void validateFlight(Flight flight) throws Exception {

        if (flight == null) {
            throw new Exception("Flight information is required.");
        }

        if (flight.getFlightNumber() == null ||
                flight.getFlightNumber().isBlank() ||
                flight.getFromCity() == null ||
                flight.getFromCity().isBlank() ||
                flight.getToCity() == null ||
                flight.getToCity().isBlank()) {

            throw new Exception("Please complete all flight fields.");
        }

        if (flight.getFlightNumber().length() > 20) {
            throw new Exception(
                    "Flight number cannot exceed 20 characters.");
        }

        if (flight.getFromCity().length() > 100 ||
                flight.getToCity().length() > 100) {

            throw new Exception(
                    "City names cannot exceed 100 characters.");
        }

        if (flight.getFromCity().trim().equalsIgnoreCase(
                flight.getToCity().trim())) {

            throw new Exception(
                    "Departure and destination cities must be different.");
        }

        if (flight.getDepartureTime() == null ||
                flight.getArrivalTime() == null) {

            throw new Exception(
                    "Departure and arrival times are required.");
        }

        if (!flight.getArrivalTime().isAfter(
                flight.getDepartureTime())) {

            throw new Exception("Arrival must be after departure.");
        }

        if (flight.getCapacity() <= 0) {
            throw new Exception("Capacity must be greater than zero.");
        }

        if (!Double.isFinite(flight.getPrice()) ||
                flight.getPrice() < 0 ||
                flight.getPrice() > 99999999.99) {

            throw new Exception("Please enter a valid flight price.");
        }
    }

    // Adds a new flight
    private void addFlight(AdminFlightVO vo) throws Exception {

        checkAdmin();
        validateFlight(vo.getFlight());

        try {
            AdminFlightDB.addFlight(vo.getFlight());
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new Exception(
                        "A flight with that number already exists.");
            }
            throw e;
        }

        vo.setOperationResult(true);
        vo.setResponseMessage("Flight added successfully!");
    }

    // Updates an existing flight
    private void updateFlight(AdminFlightVO vo) throws Exception {

        checkAdmin();

        if (vo.getFlightId() <= 0) {
            throw new Exception("Please select a valid flight.");
        }

        validateFlight(vo.getFlight());

        try {
            AdminFlightDB.updateFlight(
                    vo.getFlightId(), vo.getFlight());
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new Exception(
                        "A flight with that number already exists.");
            }
            throw e;
        }

        vo.setOperationResult(true);
        vo.setResponseMessage("Flight updated successfully!");
    }

    // Deletes an existing flight
    private void deleteFlight(AdminFlightVO vo) throws Exception {

        checkAdmin();

        if (vo.getFlightId() <= 0) {
            throw new Exception("Please select a valid flight.");
        }

        boolean deleted =
                AdminFlightDB.deleteFlight(vo.getFlightId());

        if (!deleted) {
            throw new Exception("Flight not found.");
        }

        vo.setOperationResult(true);
        vo.setResponseMessage("Flight deleted successfully!");
    }

}