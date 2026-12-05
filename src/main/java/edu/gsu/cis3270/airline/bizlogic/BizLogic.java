package edu.gsu.cis3270.airline.bizlogic;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.db.DBUtil;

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

        } else {

            throw new Exception("Unsupported action.");
        }

        return vo;
    }

    // Validates and registers a new customer
    private void register(RegistrationVO vo) throws Exception {

        // Checks whether all required fields are completed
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

        // Validates password length
        if (vo.getPassword().length() < 6) {

            throw new Exception(
                    "Password must contain at least 6 characters.");
        }

        // Validates email address
        if (!vo.getEmail().contains("@")) {

            throw new Exception(
                    "Please enter a valid email address.");
        }

        // Validates ZIP code
        if (!vo.getZip().matches("[0-9]{5}")) {

            throw new Exception(
                    "ZIP code must contain 5 digits.");
        }

        // Validates Social Security number
        if (!vo.getSsn().matches("[0-9]{9}")) {

            throw new Exception(
                    "SSN must contain 9 digits.");
        }

        try {

            DBUtil.registerUser(vo);

        } catch (SQLException e) {

            // MySQL error code for a duplicate entry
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
}