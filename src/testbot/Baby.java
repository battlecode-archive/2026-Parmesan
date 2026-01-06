package testbot;

import battlecode.common.*;
import testbot.Utils.*;

public class Baby {
    static MapLocation spawn = null;
    static boolean original;
    public static void run (RobotController rc) throws GameActionException {
        if (spawn == null) {
            original = rc.getRoundNum() < 2;
            spawn = rc.getLocation();
        }
        // check where rat king is, and explore in the opposite direction
    }
}
