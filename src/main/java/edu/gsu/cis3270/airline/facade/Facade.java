package edu.gsu.cis3270.airline.facade;

import edu.gsu.cis3270.airline.common.*;
import edu.gsu.cis3270.airline.bizlogic.BizLogic;

import java.sql.SQLException;

public class Facade implements Processable {

    private static final Facade instance = new Facade();

    private final BizLogic bizLogic = new BizLogic();

    private Facade() {
    }

    public static Facade getInstance() {
        return instance;
    }

    @Override
    public VO process(VO vo) {

        try {
            return bizLogic.process(vo);

        } catch (SQLException e) {

            e.printStackTrace();
            vo.setOperationResult(false);
            vo.setResponseMessage("Database connection or query failed.");

        } catch (Exception e) {

            vo.setOperationResult(false);
            vo.setResponseMessage(e.getMessage());

        } finally {
            vo.setPassword(null);
        }

        return vo;
    }
}