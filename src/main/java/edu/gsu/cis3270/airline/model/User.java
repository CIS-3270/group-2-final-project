
package edu.gsu.cis3270.airline.model;

public abstract class User {

    private int userId;
    private String username;
    private String firstName;

    public User(int userId, String username,
                String firstName) {

        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public abstract String getRole();
}
