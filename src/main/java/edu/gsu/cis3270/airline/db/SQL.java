package edu.gsu.cis3270.airline.db;

public class SQL {

    public static final String SELECT_USER_BY_CREDENTIALS = """
            SELECT u.user_id, u.first_name, c.username, c.role
            FROM credentials c
            JOIN users u
                ON c.credential_id = u.credential_id
            WHERE c.username = ?
            AND c.password = SHA2(?, 256)
            """;
}