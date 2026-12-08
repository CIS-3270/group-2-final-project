package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.model.Flight;
import edu.gsu.cis3270.airline.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Database access layer (JDBC) for booking, viewing, and cancelling flight reservations.
// Uses DBUtil.getConnection() (backed by DB_URL, DB_USER, DB_PASSWORD env vars) and
// PreparedStatement with ? placeholders to protect against SQL injection.
public class ReservationDB {

    // Books a flight inside an atomic database transaction after enforcing all 5 booking rules:
    // 1) valid user, 2) valid flight, 3) no duplicate booking, 4) no time conflict, 5) seat capacity.
    public static void bookFlight(int userId, int flightId)
            throws Exception {

        // Try-with-resources guarantees the JDBC Connection is closed automatically
        try (Connection connection =
                     DBUtil.getConnection()) {

            // READ_COMMITTED ensures that once row locks are acquired, our queries see
            // the latest committed bookings from any concurrent transaction
            connection.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            // Disable auto-commit so all checks and the INSERT run as one atomic transaction
            connection.setAutoCommit(false);

            try {

                // STEP 1: Lock the user's record (FOR UPDATE) so simultaneous
                // bookings for the same user are serialized and verify the user exists
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.LOCK_USER)) {

                    statement.setInt(1, userId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        // If no row matched, the user account does not exist in the users table
                        if (!result.next()) {

                            throw new Exception(
                                    "User account not found.");
                        }
                    }
                }

                // Store the flight's schedule and capacity for the conflict and seat-limit checks
                LocalDateTime departureTime;
                LocalDateTime arrivalTime;
                int capacity;

                // STEP 2: Lock the flight row (FOR UPDATE) so concurrent bookings cannot
                // overbook the last seat, and read its departure/arrival times and capacity
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.SELECT_FLIGHT_FOR_BOOKING)) {

                    statement.setInt(1, flightId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        // Reject booking if the flight ID does not exist
                        if (!result.next()) {

                            throw new Exception(
                                    "Flight not found.");
                        }

                        // Convert SQL DATETIME (Timestamp) values into Java LocalDateTime objects
                        departureTime =
                                result.getTimestamp(
                                        "departure_time")
                                        .toLocalDateTime();

                        arrivalTime =
                                result.getTimestamp(
                                        "arrival_time")
                                        .toLocalDateTime();

                        capacity =
                                result.getInt("capacity");
                    }
                }

                // STEP 3: Prevent duplicate reservations (same user booking the same flight twice)
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.CHECK_DUPLICATE_BOOKING)) {

                    statement.setInt(1, userId);
                    statement.setInt(2, flightId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        // If a row is returned, the customer already has a reservation for this flight
                        if (result.next()) {

                            throw new Exception(
                                    "You have already booked this flight.");
                        }
                    }
                }

                // STEP 4: Prevent overlapping flight schedules for the same customer.
                // SQL checks: existing_departure < new_arrival AND existing_arrival > new_departure
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.CHECK_FLIGHT_CONFLICT)) {

                    statement.setInt(1, userId);

                    // Parameter 2 compares existing f.departure_time < new arrivalTime
                    statement.setTimestamp(
                            2, Timestamp.valueOf(arrivalTime));

                    // Parameter 3 compares existing f.arrival_time > new departureTime
                    statement.setTimestamp(
                            3, Timestamp.valueOf(departureTime));

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        // If any existing booking overlaps this flight's time window, reject it
                        if (result.next()) {

                            throw new Exception(
                                    "This flight conflicts with an existing reservation.");
                        }
                    }
                }

                // STEP 5: Check whether the flight still has available seats
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.COUNT_PASSENGERS)) {

                    statement.setInt(1, flightId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (result.next()) {

                            int passengerCount =
                                    result.getInt(
                                            "passenger_count");

                            // Reject if current reservations already meet or exceed flight capacity
                            if (passengerCount >= capacity) {

                                throw new Exception(
                                        "This flight is fully booked.");
                            }
                        }
                    }
                }

                // STEP 6: All checks passed — insert the new reservation into the reservations table
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.INSERT_RESERVATION)) {

                    statement.setInt(1, userId);
                    statement.setInt(2, flightId);

                    // executeUpdate() runs the INSERT statement
                    statement.executeUpdate();
                }

                // Permanently save the booking and release the FOR UPDATE row locks
                connection.commit();

            } catch (Exception e) {

                // Undo any uncommitted changes and release locks if any check or SQL query fails
                connection.rollback();

                // Re-throw so BizLogic/Facade can report the error message to the UI
                throw e;
            }
        }
    }

    // Retrieves all reservations belonging to one user by joining reservations with flights
    // and wrapping each row into a Flight object inside a Reservation object
    public static ArrayList<Reservation> getReservations(
            int userId) throws SQLException {

        // Dynamic list to hold however many reservations the user has
        ArrayList<Reservation> reservations =
                new ArrayList<>();

        try (Connection connection =
                     DBUtil.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SELECT_RESERVATIONS)) {

            // Filter results strictly to the authenticated user's ID
            statement.setInt(1, userId);

            try (ResultSet result =
                         statement.executeQuery()) {

                // Loop through every joined row returned by Azure MySQL
                while (result.next()) {

                    // Build the associated Flight model from the flights table columns
                    Flight flight = new Flight(
                            result.getInt("flight_id"),
                            result.getString("flight_number"),
                            result.getString("from_city"),
                            result.getString("to_city"),
                            result.getTimestamp(
                                    "departure_time")
                                    .toLocalDateTime(),
                            result.getTimestamp(
                                    "arrival_time")
                                    .toLocalDateTime(),
                            result.getInt("capacity"),
                            result.getDouble("price")
                    );

                    // Build the Reservation model holding the Flight object (HAS-A relationship)
                    Reservation reservation =
                            new Reservation(
                                    result.getInt(
                                            "reservation_id"),
                                    result.getInt("user_id"),
                                    flight,
                                    result.getTimestamp(
                                            "booking_date")
                                            .toLocalDateTime()
                            );

                    reservations.add(reservation);
                }
            }
        }

        return reservations;
    }

    // Cancels a reservation ONLY if it belongs to the currently authenticated user.
    // Returns true if a row was deleted, or false if not found / owned by someone else.
    public static boolean cancelReservation(
            int reservationId, int userId)
            throws SQLException {

        try (Connection connection =
                     DBUtil.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.DELETE_RESERVATION)) {

            // Bind both reservation_id and user_id to enforce ownership in the SQL WHERE clause
            statement.setInt(1, reservationId);
            statement.setInt(2, userId);

            // executeUpdate() returns the number of deleted rows (1 on success, 0 otherwise)
            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;
        }
    }
}
