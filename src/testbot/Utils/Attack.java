package testbot.Utils;

import battlecode.common.*;

public class Attack {

    public static Boolean trapType(RobotController rc, UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;
        if (rc.getRawCheese() < 5) return false;
        if (rc.getGlobalCheese() - 5 < Helper.trapGlobalCheeseThreshold) return false;

        // TS UNFINISHED /////////////////////////////////

        // find attackable robot of type
        for (RobotInfo nearbyRobot : Helper.nearbyRobots) {
            if (nearbyRobot.getTeam() != rc.getTeam() && nearbyRobot.getType() == type) {
                // build a trap next to them if I can: CAT
                if (type == UnitType.CAT) {
                    // loop through directions starting from a random one
                    int st = Helper.rng.nextInt(8);
                    for (int i = 0; i < 8; i++) {
                        MapLocation adjLoc = nearbyRobot.getLocation().add(Helper.directions[(st + i) % 8]);
                        if (rc.canPlaceCatTrap(adjLoc)) {
                            rc.placeCatTrap(adjLoc);
                            return true;
                        }
                    }
                }
                // build a trap next to them if I can: RAT
                else {
                    if (rc.canPlaceRatTrap(nearbyRobot.getLocation())) {
                        rc.placeRatTrap(nearbyRobot.getLocation());
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public static Boolean trapKing(RobotController rc) throws GameActionException {
        return trapType(rc, UnitType.RAT_KING);
    }
    public static Boolean trapBaby(RobotController rc) throws GameActionException {
        return trapType(rc, UnitType.BABY_RAT);
    }
    public static Boolean trapCat(RobotController rc) throws GameActionException {
        return trapType(rc, UnitType.CAT);
    }

    public static Boolean attackType(RobotController rc, UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        for (RobotInfo nearbyRobot : Helper.nearbyRobots) {
            if (nearbyRobot.getTeam() != rc.getTeam() && nearbyRobot.getType() == type) {
                // attack if can
                for (MapLocation loc : Helper.getRobotLocations(nearbyRobot.getLocation(), type)) {
                    if (rc.canAttack(loc)) {
                        rc.attack(loc);
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public static Boolean attackKing(RobotController rc) throws GameActionException {
        return attackType(rc, UnitType.RAT_KING);
    }
    public static Boolean attackBaby(RobotController rc) throws GameActionException {
        return attackType(rc, UnitType.BABY_RAT);
    }
    public static Boolean attackCat(RobotController rc) throws GameActionException {
        return attackType(rc, UnitType.CAT);
    }

}
