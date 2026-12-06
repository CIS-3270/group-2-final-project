package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.common.VO;
import edu.gsu.cis3270.airline.common.RegistrationVO;
import edu.gsu.cis3270.airline.common.RecoveryVO;

import java.sql.*;

public class DBUtil {

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    // Establishes a connection to the MySQL database
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Verifies the user's login credentials
    public static boolean authenticateUser(VO vo)
            throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SELECT_USER_BY_CREDENTIALS)) {

            statement.setString(1, vo.getUsername());
            statement.setString(2, vo.getPassword());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    vo.setUserId(
                            result.getInt("user_id"));

                    vo.setFirstName(
                            result.getString("first_name"));

                    vo.setRole(
                            result.getString("role"));

                    return true;
                }

                return false;
            }
        }
    }

    // Registers a new customer in both database tables
    public static void registerUser(RegistrationVO vo)
            throws SQLException {

        try (Connection connection = getConnection()) {

            connection.setAutoCommit(false);

            try {

                int credentialId;

                // Insert the customer's login credentials
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.INSERT_CREDENTIALS,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, vo.getUsername());
                    statement.setString(2, vo.getPassword());

                    statement.executeUpdate();

                    // Retrieve the generated credential ID
                    try (ResultSet keys =
                                 statement.getGeneratedKeys()) {

                        if (keys.next()) {

                            credentialId = keys.getInt(1);

                        } else {

                            throw new SQLException(
                                    "Unable to retrieve credential ID.");
                        }
                    }
                }

                // Insert the customer's personal information
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     SQL.INSERT_USER)) {

                    statement.setInt(1, credentialId);
                    statement.setString(2, vo.getFirstName());
                    statement.setString(3, vo.getLastName());
                    statement.setString(4, vo.getAddress());
                    statement.setString(5, vo.getZip());
                    statement.setString(6, vo.getState());
                    statement.setString(7, vo.getEmail());
                    statement.setString(8, vo.getSsn());
                    statement.setString(9, vo.getSecurityQuestion());
                    statement.setString(10, vo.getSecurityAnswer());

                    statement.executeUpdate();
                }

                // Save both records
                connection.commit();

            } catch (SQLException e) {

                // Undo changes if registration fails
                connection.rollback();

                throw e;
            }
        }
    }

    // Retrieves the security question for a username
    public static String getSecurityQuestion(String username)
            throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.SELECT_SECURITY_QUESTION)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return result.getString("security_question");
                }

                return null;
            }
        }
    }

    // Resets the password if the security answer is correct
    public static boolean resetPassword(RecoveryVO vo)
            throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL.RESET_PASSWORD)) {

            statement.setString(1, vo.getPassword());
            statement.setString(2, vo.getUsername());
            statement.setString(3, vo.getSecurityAnswer());

            int rowsUpdated = statement.executeUpdate();

            return rowsUpdated > 0;
        }
    }
}