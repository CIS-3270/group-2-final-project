package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.model.Flight;
import edu.gsu.cis3270.airline.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ReservationDB {

    // Books a flight after checking all booking restrictions
    public static void bookFlight(int userId, int flightId)
            throws Exception {

        try (Connection connection =
                     DBUtil.getConnection()) {

            connection.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            connection.setAutoCommit(false);

            try {

                // Lock the user's record so simultaneous
                // bookings for the same user are serialized
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.LOCK_USER)) {

                    statement.setInt(1, userId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (!result.next()) {

                            throw new Exception(
                                    "User account not found.");
                        }
                    }
                }

                LocalDateTime departureTime;
                LocalDateTime arrivalTime;
                int capacity;

                // Lock the flight and retrieve its information
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.SELECT_FLIGHT_FOR_BOOKING)) {

                    statement.setInt(1, flightId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (!result.next()) {

                            throw new Exception(
                                    "Flight not found.");
                        }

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

                // Prevent duplicate reservations
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.CHECK_DUPLICATE_BOOKING)) {

                    statement.setInt(1, userId);
                    statement.setInt(2, flightId);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (result.next()) {

                            throw new Exception(
                                    "You have already booked this flight.");
                        }
                    }
                }

                // Prevent overlapping flight schedules
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.CHECK_FLIGHT_CONFLICT)) {

                    statement.setInt(1, userId);

                    statement.setTimestamp(
                            2, Timestamp.valueOf(arrivalTime));

                    statement.setTimestamp(
                            3, Timestamp.valueOf(departureTime));

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (result.next()) {

                            throw new Exception(
                                    "This flight conflicts with an existing reservation.");
                        }
                    }
                }

                // Check whether the flight has available seats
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

                            if (passengerCount >= capacity) {

                                throw new Exception(
                                        "This flight is fully booked.");
                            }
                        }
                    }
                }

                // Insert the reservation
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.INSERT_RESERVATION)) {

                    statement.setInt(1, userId);
                    statement.setInt(2, flightId);

                    statement.executeUpdate();
                }

                // Save the completed booking
                connection.commit();

            } catch (Exception e) {

                // Undo any changes when booking fails
                connection.rollback();

                throw e;
            }
        }
    }

    // Retrieves all reservations belonging to one user
    public static ArrayList<Reservation> getReservations(
            int userId) throws SQLException {

        ArrayList<Reservation> reservations =
                new ArrayList<>();

        try (Connection connection =
                     DBUtil.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SELECT_RESERVATIONS)) {

            statement.setInt(1, userId);

            try (ResultSet result =
                         statement.executeQuery()) {

                while (result.next()) {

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

    // Cancels a reservation owned by the current user
    public static boolean cancelReservation(
            int reservationId, int userId)
            throws SQLException {

        try (Connection connection =
                     DBUtil.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.DELETE_RESERVATION)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, userId);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;
        }
    }
}
