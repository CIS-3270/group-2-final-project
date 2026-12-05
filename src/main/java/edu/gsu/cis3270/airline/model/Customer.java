
package edu.gsu.cis3270.airline.model;

public class Customer extends User {

    public Customer(int userId, String username,
                    String firstName) {

        super(userId, username, firstName);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
