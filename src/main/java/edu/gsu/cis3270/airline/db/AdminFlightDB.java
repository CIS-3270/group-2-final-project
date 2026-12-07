package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.model.Flight;
import java.sql.*;
import java.time.LocalDateTime;

public class AdminFlightDB {

    // Adds a new flight to the database
    public static void addFlight(Flight flight)
            throws SQLException {

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL.INSERT_FLIGHT)) {

            statement.setString(1, flight.getFlightNumber());
            statement.setString(2, flight.getFromCity());
            statement.setString(3, flight.getToCity());
            statement.setTimestamp(4,
                    Timestamp.valueOf(flight.getDepartureTime()));
            statement.setTimestamp(5,
                    Timestamp.valueOf(flight.getArrivalTime()));
            statement.setInt(6, flight.getCapacity());
            statement.setDouble(7, flight.getPrice());

            statement.executeUpdate();
        }
    }

    // Updates a flight while protecting existing reservations
    public static void updateFlight(int flightId, Flight flight)
            throws Exception {

        try (Connection connection = DBUtil.getConnection()) {

            connection.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            connection.setAutoCommit(false);

            try {

                LocalDateTime currentDeparture;
                LocalDateTime currentArrival;

                // Lock the flight during the update
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.SELECT_FLIGHT_FOR_BOOKING)) {

                    statement.setInt(1, flightId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new Exception("Flight not found.");
                        }

                        currentDeparture = result.getTimestamp(
                                "departure_time").toLocalDateTime();

                        currentArrival = result.getTimestamp(
                                "arrival_time").toLocalDateTime();
                    }
                }

                int passengerCount = 0;

                // Count existing reservations
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.COUNT_PASSENGERS)) {

                    statement.setInt(1, flightId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            passengerCount =
                                    result.getInt("passenger_count");
                        }
                    }
                }

                // Protect existing passenger reservations
                if (flight.getCapacity() < passengerCount) {
                    throw new Exception(
                            "Capacity cannot be lower than "
                                    + passengerCount
                                    + " booked passengers.");
                }

                if (passengerCount > 0) {

                    boolean departureChanged =
                            !currentDeparture.equals(
                                    flight.getDepartureTime());

                    boolean arrivalChanged =
                            !currentArrival.equals(
                                    flight.getArrivalTime());

                    if (departureChanged || arrivalChanged) {
                        throw new Exception(
                                "Cannot change the flight schedule "
                                        + "while reservations exist.");
                    }
                }

                // Update the selected flight
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.UPDATE_FLIGHT)) {

                    statement.setString(1, flight.getFlightNumber());
                    statement.setString(2, flight.getFromCity());
                    statement.setString(3, flight.getToCity());
                    statement.setTimestamp(4,
                            Timestamp.valueOf(flight.getDepartureTime()));
                    statement.setTimestamp(5,
                            Timestamp.valueOf(flight.getArrivalTime()));
                    statement.setInt(6, flight.getCapacity());
                    statement.setDouble(7, flight.getPrice());
                    statement.setInt(8, flightId);

                    statement.executeUpdate();
                }

                connection.commit();

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Deletes an existing flight
    public static boolean deleteFlight(int flightId)
            throws SQLException {

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL.DELETE_FLIGHT)) {

            statement.setInt(1, flightId);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;
        }
    }
}
