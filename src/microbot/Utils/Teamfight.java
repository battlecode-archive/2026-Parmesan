package microbot.Utils;

import battlecode.common.*;

public class Teamfight extends Globals {

    public static boolean teamfight() throws GameActionException {
        boolean blockedByAllies = true;
        Direction dir = rc.getLocation().directionTo(closestEnemy.location);
        for (Direction triedDirection : new Direction[]{dir, dir.rotateRight(), dir.rotateLeft()}) {
            MapLocation loc = rc.getLocation().add(triedDirection);
            if (loc.distanceSquaredTo(closestEnemy.location) > 8) {
                if (rc.canRemoveDirt(loc)) rc.removeDirt(loc);
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return true;
                }
                MapInfo mi = rc.senseMapInfo(loc);
                if (mi.isDirt()) blockedByAllies = false;
            } else {
                for (RobotInfo enemy: enemyRobots) {
                    if (enemy.location.distanceSquaredTo(loc) <= 8) {

                    }
                }
            }
        }

        if (blockedByAllies) return false;


        return false;
    }
}
