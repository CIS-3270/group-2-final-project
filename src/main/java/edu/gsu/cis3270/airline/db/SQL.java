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
    public static final String SEARCH_FLIGHTS =
            "SELECT flight_id, flight_number, from_city, to_city, " +
                    "departure_time, arrival_time, capacity, price " +
                    "FROM flights " +
                    "WHERE (? = '' OR from_city LIKE CONCAT('%', ?, '%')) " +
                    "AND (? = '' OR to_city LIKE CONCAT('%', ?, '%')) " +
                    "AND (? IS NULL OR DATE(departure_time) = ?) " +
                    "AND (? IS NULL OR TIME(departure_time) >= ?) " +
                    "ORDER BY departure_time";
}