package economybot;

import battlecode.common.*;
import economybot.Utils.*;

public class King extends Globals {
    static boolean builtRat;

    public static void setBodyguard(int id) throws GameActionException {
        int a = (id >> 10);
        int b = id - (a << 10);
        rc.writeSharedArray(0, a);
        rc.writeSharedArray(1, b);
    }

    public static void setLocation() throws GameActionException {
        rc.writeSharedArray(2, rc.getLocation().x);
        rc.writeSharedArray(3, rc.getLocation().y);
    }

    static int lastCatTrap = -5;
    static int lastRatTrap = -5;

    public static void run () throws GameActionException {
        // Find the id of it's bodyguard
        int bodyguard = getBodyguard();
        boolean foundBodyguard = false;
        for (RobotInfo bot:nearbyRobots) if (bot.getID() == bodyguard) {
            foundBodyguard = true;
        }
        builtRat = false;
        // Place traps now
        // Cats
        MapLocation catLoc = null, catAttack = null;
        int distCat = 1000000;
        for (RobotInfo robot:nearbyRobots) if (robot.getType() == UnitType.CAT) catLoc = robot.getLocation();
        for (MapLocation cand:rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),8)) if (catLoc != null && rc.canPlaceCatTrap(cand)) {
            int dist = cand.distanceSquaredTo(catLoc);
            if (dist < distCat) {
                distCat = dist;
                catAttack = cand;
            }
        }
        if (rc.getRoundNum() - lastCatTrap >= catSpacing && catAttack != null && rc.canPlaceCatTrap(catAttack)) {
            rc.placeCatTrap(catAttack);
            lastCatTrap = rc.getRoundNum();
        }
        // Rats
        MapLocation bestTrap = null;
        int sumDistance = 100000000, enemies = 0;
        for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam() && robot.getType() == UnitType.BABY_RAT) enemies ++;
        for (MapLocation cand:rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),8)) if (rc.canPlaceRatTrap(cand)) {
            int currDistance = 0;
            for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                currDistance += cand.distanceSquaredTo(robot.getLocation());
            }
            if (currDistance < sumDistance) {
                sumDistance = currDistance;
                bestTrap = cand;
            }
        }
        if (enemies >= 1 && rc.getRoundNum() - lastRatTrap >= ratSpacing && bestTrap != null && rc.canPlaceRatTrap(bestTrap)) {
            rc.placeRatTrap(bestTrap);
            lastRatTrap = rc.getRoundNum();
        }
        // Tries to spawn robots
        MapLocation[] poss = new MapLocation[17];
        MapLocation[] canSee = rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8);
        int ptr = 0;
        for (MapLocation maploc:canSee) {
            if (rc.getLocation().distanceSquaredTo(maploc) > 4) {
                if (rc.canBuildRat(maploc)) {
                    builtRat = true;
                    poss[ptr++] = maploc;
                }
            }
        }
        if (!foundBodyguard) rc.setIndicatorString("Need a bodyguard");
        if (ptr > 0) {
            // Can build something
            int choice = rng.nextInt(ptr);
            if (!foundBodyguard && rc.canBuildRat(poss[choice])) {
                rc.buildRat(poss[choice]);
                RobotInfo robot = rc.senseRobotAtLocation(poss[choice]);
                setBodyguard(robot.getID());
            } else if (rc.getGlobalCheese() - rc.getCurrentRatCost() > safeCheeseReserve && rc.canBuildRat(poss[choice])) {
                rc.buildRat(poss[choice]);
            }
        }
        // Find the place with the minimum penalty
        Direction best = null;
        int score = 100000000;
        for (Direction dir:directions) if (rc.canMove(dir)) {
            // get the score
            MapLocation curr = rc.getLocation().add(dir);
            int currScore = 0;
            for (RobotInfo robot:nearbyRobots) if (robot.getID() != bodyguard) {
                int penalty = Math.max(0, 6 - (curr.distanceSquaredTo(robot.getLocation()) / 5));
                if (robot.getType() == UnitType.CAT) {
                    currScore += 100*penalty;
                }
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        currScore += 15*penalty;
                    } else {
                        currScore += 2*penalty;
                    }
                }
            }
            if (currScore <= score) {
                score = currScore;
                best = dir;
            }
        }
        if (best != null && rc.canMove(best) && best != Direction.CENTER) {
            rc.move(best);
        }
        // try to attack any robot
        for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam() && rc.canAttack(robot.getLocation())) {
            rc.attack(robot.getLocation());
        }
        setLocation();
    }
}
