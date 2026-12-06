package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.common.FlightSearchVO;  // holds the search criteria
import edu.gsu.cis3270.airline.model.Flight;           // one Flight object is created per result row

// java.sql contains the JDBC classes used to talk to the database:
// Connection, PreparedStatement, ResultSet, Date, Time, Types, SQLException
import java.sql.*;
import java.util.ArrayList;

// Handles all database work for flight search.
// This is the only class in the search feature that runs SQL; the screen and
// BizLogic never touch the database directly.
public class FlightDB {

    // Retrieves flights matching the customer's search criteria
    //
    // "static" means it can be called without creating a FlightDB object:
    //     FlightDB.searchFlights(vo)
    // "throws SQLException" means database errors are passed up to the caller
    // (BizLogic, then Facade), where they are turned into an error message.
    public static ArrayList<Flight> searchFlights(
            FlightSearchVO vo) throws SQLException {

        // Empty list that will hold every matching flight
        ArrayList<Flight> flights = new ArrayList<>();

        // try-with-resources: the Connection and PreparedStatement declared in
        // the parentheses are closed automatically when the block ends, even if
        // an error occurs. This prevents leaving connections open on Azure.
        try (Connection connection = DBUtil.getConnection();   // connects using DB_URL, DB_USER, DB_PASSWORD
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SEARCH_FLIGHTS)) {            // the query with 8 "?" placeholders

            // Read the city text from the search object
            String fromCity = vo.getFromCity();
            String toCity = vo.getToCity();

            // Safety check: treat a missing city as "" (no filter)
            // so the SQL comparison "? = ''" still works
            if (fromCity == null) {
                fromCity = "";
            }

            if (toCity == null) {
                toCity = "";
            }

            // Each filter in the SQL uses its value twice, for example:
            //     (? = '' OR from_city LIKE CONCAT('%', ?, '%'))
            // The first "?" checks whether the filter is blank (skip it);
            // the second "?" is the value to match. That is why each value
            // below is set into two placeholders. Placeholders are numbered
            // from 1 in the order they appear in the SQL.

            // Departure city parameters
            statement.setString(1, fromCity);
            statement.setString(2, fromCity);

            // Destination city parameters
            statement.setString(3, toCity);
            statement.setString(4, toCity);

            // Optional departure date
            if (vo.getDepartureDate() == null) {

                // No date chosen: send SQL NULL so "? IS NULL" is true
                // and the date filter is skipped
                statement.setNull(5, Types.DATE);
                statement.setNull(6, Types.DATE);

            } else {

                // Convert Java's LocalDate into the java.sql.Date type
                // that JDBC sends to MySQL
                Date departureDate =
                        Date.valueOf(vo.getDepartureDate());

                statement.setDate(5, departureDate);
                statement.setDate(6, departureDate);
            }

            // Optional departure time
            if (vo.getDepartureTime() == null) {

                // No time entered: send SQL NULL to skip the time filter
                statement.setNull(7, Types.TIME);
                statement.setNull(8, Types.TIME);

            } else {

                // Convert Java's LocalTime into java.sql.Time for MySQL
                Time departureTime =
                        Time.valueOf(vo.getDepartureTime());

                statement.setTime(7, departureTime);
                statement.setTime(8, departureTime);
            }

            // Executes the query and creates Flight objects
            //
            // executeQuery() runs the SELECT and returns a ResultSet: a table
            // of result rows. The ResultSet is also in a try-with-resources
            // block so it is closed automatically.
            try (ResultSet result = statement.executeQuery()) {

                // next() moves to the next row and returns false when
                // there are no rows left, which ends the loop
                while (result.next()) {

                    // Read each column of the current row by its column name
                    // and pass the values to the Flight constructor
                    Flight flight = new Flight(
                            result.getInt("flight_id"),
                            result.getString("flight_number"),
                            result.getString("from_city"),
                            result.getString("to_city"),
                            // MySQL DATETIME -> java.sql.Timestamp -> LocalDateTime
                            result.getTimestamp("departure_time")
                                    .toLocalDateTime(),
                            result.getTimestamp("arrival_time")
                                    .toLocalDateTime(),
                            result.getInt("capacity"),
                            result.getDouble("price")
                    );

                    // Add the new Flight object to the results list
                    flights.add(flight);
                }
            }
        }

        // Return every matching flight (an empty list if none matched)
        return flights;
    }
}
