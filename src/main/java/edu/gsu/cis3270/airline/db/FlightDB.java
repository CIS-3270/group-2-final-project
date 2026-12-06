package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.common.FlightSearchVO;
import edu.gsu.cis3270.airline.model.Flight;

import java.sql.*;
import java.util.ArrayList;

public class FlightDB {

    // Retrieves flights matching the customer's search criteria
    public static ArrayList<Flight> searchFlights(
            FlightSearchVO vo) throws SQLException {

        ArrayList<Flight> flights = new ArrayList<>();

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SEARCH_FLIGHTS)) {

            String fromCity = vo.getFromCity();
            String toCity = vo.getToCity();

            if (fromCity == null) {
                fromCity = "";
            }

            if (toCity == null) {
                toCity = "";
            }

            // Departure city parameters
            statement.setString(1, fromCity);
            statement.setString(2, fromCity);

            // Destination city parameters
            statement.setString(3, toCity);
            statement.setString(4, toCity);

            // Optional departure date
            if (vo.getDepartureDate() == null) {

                statement.setNull(5, Types.DATE);
                statement.setNull(6, Types.DATE);

            } else {

                Date departureDate =
                        Date.valueOf(vo.getDepartureDate());

                statement.setDate(5, departureDate);
                statement.setDate(6, departureDate);
            }

            // Optional departure time
            if (vo.getDepartureTime() == null) {

                statement.setNull(7, Types.TIME);
                statement.setNull(8, Types.TIME);

            } else {

                Time departureTime =
                        Time.valueOf(vo.getDepartureTime());

                statement.setTime(7, departureTime);
                statement.setTime(8, departureTime);
            }

            // Executes the query and creates Flight objects
            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Flight flight = new Flight(
                            result.getInt("flight_id"),
                            result.getString("flight_number"),
                            result.getString("from_city"),
                            result.getString("to_city"),
                            result.getTimestamp("departure_time")
                                    .toLocalDateTime(),
                            result.getTimestamp("arrival_time")
                                    .toLocalDateTime(),
                            result.getInt("capacity"),
                            result.getDouble("price")
                    );

                    flights.add(flight);
                }
            }
        }

        return flights;
    }
}
