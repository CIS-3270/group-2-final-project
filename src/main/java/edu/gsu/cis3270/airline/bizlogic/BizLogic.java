package edu.gsu.cis3270.airline.bizlogic;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.db.DBUtil;
import edu.gsu.cis3270.airline.db.FlightDB;

import java.sql.SQLException;

public class BizLogic implements Processable {

    @Override
    public VO process(VO vo) throws Exception {

        if (Actions.ACTION_LOGIN.equals(vo.getAction())) {

            if (vo.getUsername().isBlank() ||
                    vo.getPassword().isBlank()) {

                throw new Exception(
                        "Please enter your username and password.");
            }

            if (!DBUtil.authenticateUser(vo)) {

                throw new Exception(
                        "Invalid username or password.");
            }

            vo.setOperationResult(true);
            vo.setResponseMessage("Login successful!");

        } else if (Actions.ACTION_REGISTER.equals(vo.getAction())) {

            register((RegistrationVO) vo);

        } else if (Actions.ACTION_GET_QUESTION.equals(vo.getAction())) {

            getSecurityQuestion((RecoveryVO) vo);

        } else if (Actions.ACTION_RESET_PASSWORD.equals(vo.getAction())) {

            resetPassword((RecoveryVO) vo);

        } else if (Actions.ACTION_SEARCH_FLIGHTS.equals(vo.getAction())) {

            searchFlights((FlightSearchVO) vo);

        } else {

            throw new Exception("Unsupported action.");
        }

        return vo;
    }

    // Validates and registers a new customer
    private void register(RegistrationVO vo) throws Exception {

        if (vo.getFirstName().isBlank() ||
                vo.getLastName().isBlank() ||
                vo.getAddress().isBlank() ||
                vo.getZip().isBlank() ||
                vo.getState().isBlank() ||
                vo.getUsername().isBlank() ||
                vo.getPassword().isBlank() ||
                vo.getEmail().isBlank() ||
                vo.getSsn().isBlank() ||
                vo.getSecurityQuestion().isBlank() ||
                vo.getSecurityAnswer().isBlank()) {

            throw new Exception("Please complete all fields.");
        }

        if (vo.getPassword().length() < 6) {

            throw new Exception(
                    "Password must contain at least 6 characters.");
        }

        if (!vo.getEmail().contains("@")) {

            throw new Exception(
                    "Please enter a valid email address.");
        }

        if (!vo.getZip().matches("[0-9]{5}")) {

            throw new Exception(
                    "ZIP code must contain 5 digits.");
        }

        if (!vo.getSsn().matches("[0-9]{9}")) {

            throw new Exception(
                    "SSN must contain 9 digits.");
        }

        try {

            DBUtil.registerUser(vo);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                throw new Exception(
                        "A unique account field already exists.");
            }

            throw e;
        }

        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Registration successful! You can now log in.");
    }

    // Retrieves the security question for a username
    private void getSecurityQuestion(RecoveryVO vo)
            throws Exception {

        if (vo.getUsername().isBlank()) {

            throw new Exception(
                    "Please enter your username.");
        }

        String question =
                DBUtil.getSecurityQuestion(vo.getUsername());

        if (question == null || question.isBlank()) {

            throw new Exception(
                    "No recovery question found.");
        }

        vo.setSecurityQuestion(question);
        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Please answer your security question.");
    }

    // Validates information before resetting the password
    private void resetPassword(RecoveryVO vo)
            throws Exception {

        if (vo.getUsername().isBlank() ||
                vo.getSecurityAnswer().isBlank() ||
                vo.getPassword().isBlank()) {

            throw new Exception(
                    "Please complete all fields.");
        }

        if (vo.getPassword().length() < 6) {

            throw new Exception(
                    "Password must contain at least 6 characters.");
        }

        if (!DBUtil.resetPassword(vo)) {

            throw new Exception(
                    "Incorrect security answer or password not updated.");
        }

        vo.setOperationResult(true);
        vo.setResponseMessage(
                "Password successfully reset!");
    }

    // Searches for flights using the provided criteria
    private void searchFlights(FlightSearchVO vo)
            throws Exception {

        if (!Session.isLoggedIn()) {

            throw new Exception("Please log in first.");
        }

        vo.setFlights(FlightDB.searchFlights(vo));

        vo.setOperationResult(true);

        if (vo.getFlights().isEmpty()) {

            vo.setResponseMessage(
                    "No matching flights found.");

        } else {

            vo.setResponseMessage(
                    vo.getFlights().size()
                            + " flight(s) found.");
        }
    }
}