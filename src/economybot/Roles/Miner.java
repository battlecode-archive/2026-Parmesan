package economybot.Roles;

import battlecode.common.*;
import economybot.Utils.*;

public class Miner {

    public static void run(RobotController rc) throws GameActionException {
        Movement.explore(rc);
        Movement.indicateAllExplorePoints(rc);
        Vision.lookAround();
    }

    public static void init(RobotController rc) throws GameActionException {

    }
}