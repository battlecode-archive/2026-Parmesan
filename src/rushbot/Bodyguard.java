package rushbot;

import battlecode.common.*;
import rushbot.Utils.*;

public class Bodyguard extends Globals {
    static MapLocation king = null;
    static MapLocation lastFound = null;

    public static void run () throws GameActionException {
        // Search for king location
        king = null;
        for (int i = 0; i < 2 && king == null; i ++) {
            for (RobotInfo robot : nearbyRobots)
                if (robot.getTeam() == rc.getTeam() && robot.getType() == UnitType.RAT_KING) {
                    king = robot.getLocation();
                    rc.setIndicatorDot(rc.getLocation(), 255, 0, 0);
                    rc.setIndicatorDot(king, 0, 255, 0);
                }
            if (king == null) {
                if (rc.canTurn()) {
                    rc.turn(directions[rng.nextInt()%8]);
                }
            }
        }
//        Navigator.moveTo(king);
        if (king == null) king = lastFound;
        if (king != null) {
            Navigator.moveTo(king);
            rc.setIndicatorString("" + king);
        }
        lastFound = king;
    }
}
