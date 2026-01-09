package econbutnewattack.Roles.economybot;

import battlecode.common.Clock;
import battlecode.common.GameActionException;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import econbutnewattack.Roles.economybot.Utils.Comms;
import econbutnewattack.Roles.economybot.Utils.Globals;
import econbutnewattack.Roles.economybot.Utils.Movement;
import econbutnewattack.Roles.economybot.Utils.Vision;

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
