package testbot;

import battlecode.common.*;

public class Baby {
    static MapLocation spawn = null;
    static boolean original;
    public static void run (RobotController rc) throws GameActionException {
        if (spawn == null) {
            original = rc.getRoundNum() < 2;
            spawn = rc.getLocation();
        }
        
    }
}
