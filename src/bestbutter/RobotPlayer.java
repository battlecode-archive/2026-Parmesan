package bestbutter;

import bestbutter.Baby;
import bestbutter.King;
import battlecode.common.Clock;
import battlecode.common.GameActionException;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import bestbutter.Utils.Comms;
import bestbutter.Utils.Globals;
import bestbutter.Utils.Movement;
import bestbutter.Utils.Vision;

public class RobotPlayer {
    public static void run (RobotController rc) throws GameActionException {
        Globals.init(rc);

        Vision.init();
        Comms.init();
        Movement.init();
        while (true) {
            try {

                Globals.startTurn();
                Vision.startTurn();
                Comms.startTurn();

                switch (rc.getType()){
                    case UnitType.BABY_RAT:
                        Baby.run();
                        break;

                    case UnitType.RAT_KING:
                        King.run();
                        break;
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
