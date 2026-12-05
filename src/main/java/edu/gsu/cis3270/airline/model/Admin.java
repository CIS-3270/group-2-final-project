
package edu.gsu.cis3270.airline.model;

public class Admin extends User {

    public Admin(int userId, String username,
                 String firstName) {

        super(userId, username, firstName);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
