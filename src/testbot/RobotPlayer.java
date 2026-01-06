package testbot;

import battlecode.common.*;

import testbot.Utils.*;

import java.util.Random;
public class RobotPlayer {
    public static void run (RobotController rc) throws GameActionException {
        Helper.init(rc);
        Vision.init(rc);
        Comms.init(rc);
        while (true) {
            Vision.startTurn(rc);
            Helper.startTurn();
            Comms.startTurn(rc);
            switch (rc.getType()) {
                case UnitType.BABY_RAT: Baby.run(rc);
                case UnitType.RAT_KING: King.run(rc);
            }
        }
    }
}
