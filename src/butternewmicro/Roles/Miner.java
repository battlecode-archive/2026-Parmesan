package butternewmicro.Roles;

import battlecode.common.*;
import butternewmicro.Utils.*;

public class Miner extends Globals {

    final static int minerReturnThreshold = 80;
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
    public static Boolean returningToKing = false;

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
            if (rc.getRawCheese() >= minerSecondaryReturnThreshold || rc.getRawCheese() >= rc.getGlobalCheese()) {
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
        if (rc.getRawCheese() == 0) {
            returningToKing = false;
            return;
        }
        rc.setIndicatorString("miner: returning to king");
        if (rc.getLocation().distanceSquaredTo(closestKing) <= 8) {
            // uhhhh choose a good way to turn to face the king
            if (rc.canTurn()) {
                Direction dir = rc.getLocation().directionTo(closestKing);
                if (rc.canTurn(dir)) Vision.turn(dir);
                else {
                    if (rc.canTurn(dir.rotateLeft())) Vision.turn(dir.rotateLeft());
                    else {
                        if (rc.canTurn(dir.rotateRight())) Vision.turn(dir.rotateRight());
                        else {
                            if (rc.canTurn(dir.rotateLeft().rotateLeft())) Vision.turn(dir.rotateLeft().rotateLeft());
                            else {
                                if (rc.canTurn(dir.rotateRight().rotateRight())) Vision.turn(dir.rotateRight().rotateRight());
                            }
                        }
                    }
                }
            }
            if (rc.canTransferCheese(closestKing, rc.getRawCheese()))
                rc.transferCheese(closestKing, rc.getRawCheese());
            return;
        }
        Navigator.moveTo(closestKing, true);

        if (!urgent) for (Direction d: adjacentDirections) {
            if (rc.canPickUpCheese(rc.getLocation().add(d))) {
                rc.pickUpCheese(rc.getLocation().add(d));
            }
        }

        MapLocation loc = closestKing;
        if (rc.canTransferCheese(loc, rc.getRawCheese())) {
            rc.transferCheese(loc, rc.getRawCheese());
            cheese = null;
            returningToKing = false;
        }
    }

    public static Boolean shouldBeMiner() throws GameActionException {
        if (rc.getRawCheese() == 0) returningToKing = false;
        if (mine != null || cheese != null || returningToKing) return true;
        if (findMine()) return true;
        return false;
    }

    static int knownSym = 0;

    public static void run() throws GameActionException {

        if (cheese != null) {
            rc.setIndicatorLine(rc.getLocation(), cheese, 0, 255, 0);
        }
        // return to king
        if (returningToKing) {
            returnToKing(false);
            return;
        }

        // read the help signals
        if (rc.readSharedArray(60) > 0) {
            returnToKing(true);
            return;
        }

        // choose the closest thing to attack
        if (enemyRobots.length > 0) {
            if (rc.getGlobalCheese() > emergencyReserve && rc.getRawCheese() <= 20) {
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
                if (returningToKing) return;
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
                Navigator.moveTo(mine, Math.max(Math.abs(mine.x-rc.getLocation().x), Math.abs(mine.y-rc.getLocation().y)) > 2);
                if (rc.canTurn()) {
                    Vision.turn(rc.getLocation().directionTo(mine));
                    checkMineVacancy();
                }
            }

            // look for cheese
            findCheese();
        }
    }
}