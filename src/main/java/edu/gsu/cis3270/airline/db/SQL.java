package edu.gsu.cis3270.airline.db;

public class SQL {

    // Retrieves user information using login credentials
    public static final String SELECT_USER_BY_CREDENTIALS =
            "SELECT u.user_id, u.first_name, c.role " +
                    "FROM credentials c " +
                    "JOIN users u ON c.credential_id = u.credential_id " +
                    "WHERE c.username = ? AND c.password = SHA2(?, 256)";

    // Inserts login credentials for a new customer
    public static final String INSERT_CREDENTIALS =
            "INSERT INTO credentials (username, password, role) " +
                    "VALUES (?, SHA2(?, 256), 'CUSTOMER')";

    // Inserts personal information for a new customer
    public static final String INSERT_USER =
            "INSERT INTO users (credential_id, first_name, " +
                    "last_name, address, zip, state, email, ssn, " +
                    "security_question, security_answer) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, SHA2(LOWER(TRIM(?)), 256))";

    // Retrieves the security question associated with a username
    public static final String SELECT_SECURITY_QUESTION =
            "SELECT u.security_question " +
                    "FROM users u " +
                    "JOIN credentials c ON u.credential_id = c.credential_id " +
                    "WHERE c.username = ?";

    // Updates the password if the security answer is correct
    public static final String RESET_PASSWORD =
            "UPDATE credentials c " +
                    "JOIN users u ON c.credential_id = u.credential_id " +
                    "SET c.password = SHA2(?, 256) " +
                    "WHERE c.username = ? " +
                    "AND u.security_answer = SHA2(LOWER(TRIM(?)), 256)";

    // Searches flights using optional search criteria
    //
    // Each "?" is a placeholder filled in by FlightDB with a PreparedStatement
    // (8 placeholders in total). Every filter uses the pattern
    // "(<blank check> OR <real filter>)", so a filter the user left empty
    // is skipped and every flight passes it:
    //   - From/To city: if the text is '' skip it; otherwise LIKE '%text%'
    //     matches partial names (e.g. "Atl" matches "Atlanta").
    //   - Date: if NULL skip it; otherwise DATE(departure_time) must equal it.
    //   - Time: if NULL skip it; otherwise the flight must depart at or after it.
    // Results are sorted from earliest to latest departure.
    public static final String SEARCH_FLIGHTS =
            "SELECT flight_id, flight_number, from_city, to_city, " +
                    "departure_time, arrival_time, capacity, price " +
                    "FROM flights " +
                    "WHERE (? = '' OR from_city LIKE CONCAT('%', ?, '%')) " +
                    "AND (? = '' OR to_city LIKE CONCAT('%', ?, '%')) " +
                    "AND (? IS NULL OR DATE(departure_time) = ?) " +
                    "AND (? IS NULL OR TIME(departure_time) >= ?) " +
                    "ORDER BY departure_time";

    // Locks the user's record during booking using FOR UPDATE so simultaneous
    // booking requests by the same user execute one at a time (prevents race conditions)
    public static final String LOCK_USER =
            "SELECT user_id FROM users " +
            "WHERE user_id = ? FOR UPDATE";

    // Retrieves the flight's schedule and capacity while locking the flight row (FOR UPDATE)
    // so two customers booking the last seat at the same instant cannot overbook the flight
    public static final String SELECT_FLIGHT_FOR_BOOKING =
            "SELECT flight_id, departure_time, " +
            "arrival_time, capacity " +
            "FROM flights " +
            "WHERE flight_id = ? FOR UPDATE";

    // Checks whether a customer already booked this flight (prevents duplicate bookings;
    // uses ? placeholders with PreparedStatement to prevent SQL injection)
    public static final String CHECK_DUPLICATE_BOOKING =
            "SELECT reservation_id FROM reservations " +
            "WHERE user_id = ? AND flight_id = ?";

    // Checks whether the customer has any existing booked flight whose time window overlaps
    // the new flight: two intervals overlap iff existing_departure < new_arrival AND
    // existing_arrival > new_departure (back-to-back flights touching at the exact boundary are allowed)
    public static final String CHECK_FLIGHT_CONFLICT =
            "SELECT r.reservation_id " +
            "FROM reservations r " +
            "JOIN flights f ON r.flight_id = f.flight_id " +
            "WHERE r.user_id = ? " +
            "AND f.departure_time < ? " +
            "AND f.arrival_time > ?";

    // Counts how many passengers currently hold reservations on this flight
    // so ReservationDB can verify passenger_count < capacity before inserting
    public static final String COUNT_PASSENGERS =
            "SELECT COUNT(*) AS passenger_count " +
            "FROM reservations WHERE flight_id = ?";

    // Creates a new reservation row (MySQL auto-generates reservation_id and defaults booking_date)
    public static final String INSERT_RESERVATION =
            "INSERT INTO reservations (user_id, flight_id) " +
            "VALUES (?, ?)";

    // Retrieves all reservations belonging to one user by joining reservations (r) with flights (f)
    // so both Reservation and Flight model objects can be reconstructed, sorted by departure time
    public static final String SELECT_RESERVATIONS =
            "SELECT r.reservation_id, r.user_id, " +
            "r.booking_date, f.flight_id, f.flight_number, " +
            "f.from_city, f.to_city, f.departure_time, " +
            "f.arrival_time, f.capacity, f.price " +
            "FROM reservations r " +
            "JOIN flights f ON r.flight_id = f.flight_id " +
            "WHERE r.user_id = ? " +
            "ORDER BY f.departure_time";

    // Deletes a reservation ONLY if both reservation_id AND user_id match,
    // enforcing session-based ownership so no user can cancel someone else's reservation
    public static final String DELETE_RESERVATION =
            "DELETE FROM reservations " +
            "WHERE reservation_id = ? AND user_id = ?";

    // Adds a new flight
    public static final String INSERT_FLIGHT =
        "INSERT INTO flights " +
        "(flight_number, from_city, to_city, " +
        "departure_time, arrival_time, capacity, price) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

    // Updates an existing flight
    public static final String UPDATE_FLIGHT =
        "UPDATE flights SET " +
        "flight_number = ?, " +
        "from_city = ?, " +
        "to_city = ?, " +
        "departure_time = ?, " +
        "arrival_time = ?, " +
        "capacity = ?, " +
        "price = ? " +
        "WHERE flight_id = ?";

    // Deletes an existing flight
    public static final String DELETE_FLIGHT =
        "DELETE FROM flights WHERE flight_id = ?";

}