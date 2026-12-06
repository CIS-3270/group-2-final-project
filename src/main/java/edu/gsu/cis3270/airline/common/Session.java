package edu.gsu.cis3270.airline.common;

import edu.gsu.cis3270.airline.model.User;

public class Session {

    // Stores the currently logged-in user
    private static User currentUser;

    // Establishes a session after successful login
    public static void setCurrentUser(User user) {

        currentUser = user;
    }

    // Returns the currently logged-in user
    public static User getCurrentUser() {

        return currentUser;
    }

    // Checks whether a user is logged in
    public static boolean isLoggedIn() {

        return currentUser != null;
    }

    // Checks whether the current user is an administrator
    public static boolean isAdmin() {

        return currentUser != null &&
                currentUser.getRole().equals("ADMIN");
    }

    // Ends the current user's session
    public static void logout() {

        currentUser = null;
    }
}