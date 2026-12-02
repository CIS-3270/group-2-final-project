package edu.gsu.cis3270.airline.db;

import edu.gsu.cis3270.airline.common.VO;
import java.sql.*;

public class DBUtil {

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean authenticateUser(VO vo) throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SQL.SELECT_USER_BY_CREDENTIALS)) {

            statement.setString(1, vo.getUsername());
            statement.setString(2, vo.getPassword());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    vo.setFirstName(result.getString("first_name"));
                    vo.setRole(result.getString("role"));
                    return true;
                }

                return false;
            }
        }
    }
}