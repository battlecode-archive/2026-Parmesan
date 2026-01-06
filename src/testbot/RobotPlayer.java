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
            Helper.startTurn(rc);
            Vision.startTurn(rc);
            Comms.startTurn(rc);
            try {
                switch (rc.getType()){
                    case UnitType.BABY_RAT: Baby.run(rc); break;
                    case UnitType.RAT_KING: King.run(rc); break;
                }
                Clock.yield();
            }
            catch (GameActionException e) {
                System.out.println("GameActionException");
                e.printStackTrace();

            } catch (Exception e) {
                System.out.println("Exception");
                e.printStackTrace();
            }
        }
    }
}
