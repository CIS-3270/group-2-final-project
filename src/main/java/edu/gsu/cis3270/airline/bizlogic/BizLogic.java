package edu.gsu.cis3270.airline.bizlogic;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.db.DBUtil;

public class BizLogic implements Processable {

    @Override
    public VO process(VO vo) throws Exception {

        if (Actions.ACTION_LOGIN.equals(vo.getAction())) {

            if (vo.getUsername().isBlank() ||
                    vo.getPassword().isBlank()) {

                throw new Exception("Please enter your username and password.");
            }

            if (!DBUtil.authenticateUser(vo)) {
                throw new Exception("Invalid username or password.");
            }

            vo.setOperationResult(true);
            vo.setResponseMessage("Login successful!");
        } else {
            throw new Exception("Unsupported action.");
        }

        return vo;
    }
}