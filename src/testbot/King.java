package testbot;

import battlecode.common.*;
import testbot.Utils.*;

public class King {
    public static MapLocation tryDirection (RobotController rc, Direction dir) {
        return rc.getLocation().add(dir);
    }
    public static void run (RobotController rc) throws GameActionException {
        // Tries to spawn robots
        MapLocation[] poss = new MapLocation[8];
        int ptr = 0;
        for (int i = 0; i < 8; i ++) if (rc.canBuildRat(tryDirection(rc, Constants.directions[i]))) {
            poss[ptr++] = tryDirection(rc, Constants.directions[i]);
        }
        if (ptr > 0) {
            // Can build something
            int choice = Helper.rng.nextInt(ptr);
            if (rc.canBuildRat(poss[choice])) {
                rc.buildRat(poss[choice]);
            }
        }
        // Move away from cats
        MapInfo[] surroundings = rc.senseNearbyMapInfos();
    }
}
