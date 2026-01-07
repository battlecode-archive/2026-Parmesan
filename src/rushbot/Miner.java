package rushbot;

import battlecode.common.*;
import rushbot.Utils.*;

public class Miner {

    public static void run(RobotController rc) throws GameActionException {
        Movement.explore(rc);
        Vision.lookAround();
    }
}
