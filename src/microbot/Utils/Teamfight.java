package microbot.Utils;

import battlecode.common.*;

import java.util.ArrayList;

public class Teamfight extends Globals {

    public static final int[] cheeseToUse = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 2, 0, 0
            , 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 0, 0, 0, 0, 1, 2,
            2, 2, 2, 2, 2, 2, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
            , 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2};

    ArrayList<Direction> getSafeDirections () throws GameActionException {
        ArrayList<Direction> safeDirections = new ArrayList<>();
        for (Direction attempt: Direction.DIRECTION_ORDER) {
            boolean safe = true;
            MapLocation loc = rc.getLocation().add(attempt);
            if(!rc.canMove(attempt) && attempt!=Direction.CENTER)
                continue;
            boolean multiple = false;
            for (RobotInfo enemy: enemyRobots) {
                if (enemy.location.distanceSquaredTo(loc) <= 2) {
                    MapLocation left = loc.add(loc.directionTo(enemy.location).rotateLeft().rotateLeft());
                    MapLocation right = loc.add(loc.directionTo(enemy.location).rotateRight().rotateRight());
                    if ((Vision.hasSeenLocation(left) && !Vision.isPassableWithDig(left)) && (Vision.hasSeenLocation(right) && !Vision.isPassableWithDig(right))) {
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                    } else {
                        if (loc.distanceSquaredTo(enemy.location) == 1) {
                            safe = false;
                            break;
                        } else if (rc.getHealth() + (rc.isActionReady() ? cheeseToUse[enemy.health] : 0) < enemy.health) {
                            safe = false;
                            break;
                        }
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                    }
                } else if (enemy.location.distanceSquaredTo(loc) <= 8) {
                    if (rc.getHealth() < enemy.health || multiple) {
                        safe = false;
                        break;
                    } else {
                        multiple = true;
                    }
                }
            }
            if (safe) safeDirections.add(attempt);
        }
        return safeDirections;
    }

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
