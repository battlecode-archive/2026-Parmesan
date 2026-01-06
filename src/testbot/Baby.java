package testbot;

import battlecode.common.*;
import testbot.Utils.*;

public class Baby {
    static MapLocation spawn = null;
    static MapLocation rush = null;
    static boolean original;
    public static void run (RobotController rc) throws GameActionException {
        if (spawn == null) {
            original = rc.getRoundNum() < 8;
            spawn = rc.getLocation();
        }
        if (original) {
            // guess symmetry
            if (rush == null) {
                int pray = Helper.rng.nextInt(3);
                if (pray == 0) {
                    rush = new MapLocation(Helper.width - spawn.x, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, Helper.height - spawn.y);
                } else {
                    rush = new MapLocation(Helper.width - spawn.x, Helper.height - spawn.y);
                }
            }
            // no need to return, should be suicidal
            Pathfind.bug(rc, rush);
        }
    }
}
