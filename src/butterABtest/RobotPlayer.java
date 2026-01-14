package butterABtest;

import butterABtest.Baby;
import butterABtest.King;
import battlecode.common.Clock;
import battlecode.common.GameActionException;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import butterABtest.Utils.Comms;
import butterABtest.Utils.Globals;
import butterABtest.Utils.Movement;
import butterABtest.Utils.Vision;

public class RobotPlayer {
    public static void run (RobotController rc) throws GameActionException {
        Globals.init(rc);

        while (true) {
            try {

                Globals.startTurn();

                switch (rc.getType()){
                    case UnitType.BABY_RAT:
                        Baby.run();
                        break;

                    case UnitType.RAT_KING:
                        King.run();
                        break;
                }

                Globals.endTurn();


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
