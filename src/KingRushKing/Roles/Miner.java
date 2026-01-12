package KingRushKing.Roles;

import KingRushKing.Utils.*;
import battlecode.common.*;

public class Miner extends Globals {

    final static int minerReturnThreshold = 35;
    final static double distanceScaling = 0.013;
    final static int minerSecondaryReturnThreshold = 20;

    static final Direction[] mineDirections = {
            Direction.CENTER,
            Direction.NORTH,
            Direction.NORTHEAST,
            Direction.EAST,
            Direction.SOUTHEAST,
            Direction.SOUTH,
            Direction.SOUTHWEST,
            Direction.WEST,
            Direction.NORTHWEST
    };

    static FastSet mineBlacklist = new FastSet();

    static MapLocation mine = null;
    static MapLocation cheese = null;
    static Boolean returningToKing = false;

    public static Boolean amOccupyingMine(MapLocation loc) {
        return rc.getLocation().isAdjacentTo(loc);
    }

    public static Boolean mineIsOccupied(MapLocation loc) throws GameActionException {
        for (Direction dir : mineDirections) {
            // tile in the 3x3 around the cheese mine

            // if its your current location, then you own the mine :)
            if (loc.add(dir).equals(rc.getLocation())) {
                return false;
            }

            if (!rc.canSenseRobotAtLocation(loc.add(dir))) {
                continue;
            }
            return true;
        }
        return false;
    }

    // returns true if a vacant cheese mine is found
    public static Boolean findMine() throws GameActionException {
        for (MapInfo info : surroundings) {
            if (info.hasCheeseMine()) {
                MapLocation loc = info.getMapLocation();
                if (mineIsOccupied(loc)) continue;

                mine = loc;
                return true;
            }
        }
        return false;
    }

    // finds a cheese to go and pickup
    public static Boolean findCheese() throws GameActionException {
        for (MapInfo info : surroundings) {
            if (info.getCheeseAmount() > 0) {
                cheese = info.getMapLocation();
                return true;
            }
        }
        return false;
    }

    public static Boolean checkMineVacancy() throws GameActionException {
        if (mineIsOccupied(mine)) {
            // return to king if i have a respectable amount of cheese
            if ((double)rc.getRawCheese() >= (double)minerReturnThreshold+(double)rc.getLocation().bottomLeftDistanceSquaredTo(closestKing())*distanceScaling || (rc.getRawCheese() >= minerSecondaryReturnThreshold && rc.getRawCheese() >= rc.getGlobalCheese())) {
                returningToKing = true;
                returnToKing(false);
            }
            // otherwise ditch mine and become soldier
            else {
                mine = null;
                cheese = null;
                returningToKing = false;
            }
            return false;
        }
        return true;
    }

    public static void returnToKing(boolean urgent) throws GameActionException {
        rc.setIndicatorString("miner: returning to king");
        Navigator.moveTo(closestKing(), true);

        for (Direction d: adjacentDirections) if (!urgent) {
            if (rc.canPickUpCheese(rc.getLocation().add(d))) {
                rc.pickUpCheese(rc.getLocation().add(d));
            }
        }

        MapLocation loc = closestKing();
        if (rc.canTransferCheese(loc, rc.getRawCheese())) {
            rc.transferCheese(loc, rc.getRawCheese());
            cheese = null;
            returningToKing = false;
        }

        /*
        for (RobotInfo robot : nearbyRobots) {
            if (robot.getTeam().equals(rc.getTeam()) && robot.getType().isRatKingType()) {
                if (rc.canTransferCheese(robot.getLocation(), rc.getRawCheese())) {
                    rc.transferCheese(robot.getLocation(), rc.getRawCheese());

                    mine = null;
                    cheese = null;
                    returningToKing = false;
                }
            }
        }
        */


//        if (rc.canTransferCheese(closestKing(), rc.getRawCheese())) {
//            rc.transferCheese(closestKing(), rc.getRawCheese());
//
//            mine = null;
//            cheese = null;
//            returningToKing = false;
//        }
    }

    public static Boolean shouldBeMiner() throws GameActionException {
        if (rc.getRawCheese() == 0) returningToKing = false;
        if (mine != null || cheese != null || returningToKing) return true;
        if (findMine()) return true;
        return false;
    }

    static int knownSym = 0;

    public static void run() throws GameActionException {
        // read the help signals
        if (rc.readSharedArray(60) > 0) {
            returnToKing(true);
            return;
        }

        // return to king
        if (returningToKing) {
            returnToKing(false);
            return;
        }

        // choose the closest thing to attack
        if (enemyRobots.length > 0) {
            if (rc.getGlobalCheese() > emergencyReserve && rc.getRawCheese() <= 40) {
                // attack the enemy
                RobotInfo target = null;
                for (RobotInfo robot:enemyRobots) if (robot.getType() == UnitType.BABY_RAT) {
                    if (target == null) target = robot;
                    else if (rc.getLocation().distanceSquaredTo(target.getLocation()) > rc.getLocation().distanceSquaredTo(robot.getLocation())) {
                        target = robot;
                    }
                }
                if (target != null) {
                    Attack.attackBaby();
                    return;
                }
            } else {
                // run to safety with the cheese
                returningToKing = true;
                returnToKing(true);
                return;
            }
        }

        // pick up cheese
        if (cheese != null) {
            if (mine != null && !checkMineVacancy()) return;

            rc.setIndicatorString("miner: picking up cheese");

            // check that the cheese is still there
            if (rc.canSenseLocation(cheese) && rc.senseMapInfo(cheese).getCheeseAmount() <= 0) {
                cheese = null;
            }

            // cheese still there
            else {
                Navigator.moveTo(cheese, true);

                if (rc.canPickUpCheese(cheese)) {
                    rc.pickUpCheese(cheese);
                    Vision.pickUpCheese(cheese);

                    cheese = null;

                    // check to return if i have a lot of cheese
                    if (rc.getRawCheese() >= minerReturnThreshold || rc.getRawCheese() >= rc.getGlobalCheese()) {
                        returningToKing = true;
                        returnToKing(false);
                    }

                    // look for next cheese, and turn towards
                    if (findCheese()) {
                        if (rc.canTurn()) {
                            Vision.turn(rc.getLocation().directionTo(cheese));
                        }
                    }
                    // no cheese found, turn towards the mine
                    else {
                        if (rc.canTurn()) {
                            Vision.turn(rc.getLocation().directionTo(mine));
                        }
                    }
                }
                return;
            }
        }

        // move towards the mine, and then circle on the mine, looking for cheese
        if (mine != null) {
            if (!checkMineVacancy()) return;

            rc.setIndicatorString("miner: occupying mine, looking for cheese");

            // try to place a trap at (+1, +1) and (-1, -1)
            // if (rc.canPlaceRatTrap(mine.add(Direction.NORTHEAST))) rc.placeRatTrap(mine.add(Direction.NORTHEAST));
            // if (rc.canPlaceRatTrap(mine.add(Direction.SOUTHWEST))) rc.placeRatTrap(mine.add(Direction.SOUTHWEST));

            // if im at the mine, scan
            if (rc.getLocation().equals(mine)) {
                if (rc.canTurn()) {
                    Vision.turn(Vision.bestTurn());
                }
            }
            // otherwise move towards the mine
            else {
                Navigator.moveTo(mine, false);
                if (rc.canTurn()) {
                    Vision.turn(rc.getLocation().directionTo(mine));
                    checkMineVacancy();
                }
            }

            // look for cheese
            findCheese();
        }
    }

//    static MapLocation cheese = null;
//    static MapLocation mine = null;
//
//    public static void run () throws GameActionException {
//        if (cheese != null) {
//            boolean nocheese = false;
//            if (Vision.getCheese(cheese) <= 0) {
//                cheese = null;
//                nocheese = true;
//            }
//            if (!nocheese) {
//                Navigator.moveTo(cheese, true);
//                if (rc.canPickUpCheese(cheese)) {
//                    rc.pickUpCheese(cheese);
//                    Vision.pickUpCheese(cheese);
//                    cheese = null;
//                    if (rc.canTurn()) {
//                        if (mine == null) {
//                            Vision.turn(Vision.bestTurn());
//                            for (MapInfo mi : rc.senseNearbyMapInfos()) {
//                                if (Vision.isMine(mi.getMapLocation())) {
//                                    mine = mi.getMapLocation();
//                                }
//                            }
//                        } else if (rc.getLocation().equals(mine)) {
//                            Vision.turn(Vision.bestTurn());
//                        } else
//                            Vision.turn(rc.getLocation().directionTo(mine));
//                    }
//                }
//            }
//        }
//        if (mine != null) {
//            // try to place a trap at (+1, +1) and (-1, -1)
//            if (rc.canPlaceRatTrap(mine.add(Direction.NORTHEAST))) rc.placeRatTrap(mine.add(Direction.NORTHEAST));
//            if (rc.canPlaceRatTrap(mine.add(Direction.SOUTHWEST))) rc.placeRatTrap(mine.add(Direction.SOUTHWEST));
//        }
//        if (cheeseThreshold <= rc.getRawCheese() || rc.getRawCheese() > rc.getGlobalCheese()){
//            Navigator.moveTo(closestKing(), true);
//            if (rc.canTransferCheese(closestKing(), rc.getRawCheese()))
//                rc.transferCheese(closestKing(), rc.getRawCheese());
//            return;
//        }
//        if (mine != null) {
//            Movement.circle(mine);
//            if (rc.canTurn()) {
//                Direction dir = Vision.bestTurn();
//                Vision.turn(dir);
//                for (MapInfo mi: rc.senseNearbyMapInfos()) {
//                    if (Vision.getCheese(mi.getMapLocation()) > 0) {
//                        cheese = mi.getMapLocation();
//                        break;
//                    }
//                }
//            }
//            return;
//        }
//        Movement.explore();
//        Movement.indicateAllExplorePoints();
//        Vision.lookAround();
//
//        for (MapInfo mi: rc.senseNearbyMapInfos()) {
//            /*
//            if (Vision.isMine(mi.getMapLocation())) {
//                mine = mi.getMapLocation();
//                break;
//            }
//            */
//            if (cheese == null && Vision.getCheese(mi.getMapLocation()) > 0) {
//                cheese = mi.getMapLocation();
//                break;
//            }
//        }
//    }
//
//    public static void init () throws GameActionException {
//
//    }
}