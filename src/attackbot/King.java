package attackbot;

import battlecode.common.*;
import attackbot.Utils.Comms;
import attackbot.Utils.Globals;

public class King extends Globals {
    static boolean builtRat;

    static int lastCatTrap = -5;
    static int lastRatTrap = -5;

    public static void run () throws GameActionException {

        if (healthLost > 0 && rc.getHealth() < 200 && rc.getGlobalCheese() > 5) {
            Comms.panic();
        }

        // Check for symmetry updates
        for (Message msg:rc.readSqueaks(-1)) {
            if (msg.getBytes() < 8 && (msg.getBytes()|symmetry) != symmetry) {
                symmetry |= msg.getBytes();
                Comms.updateSymmetry(symmetry);
            }
        }
        builtRat = false;
        // Place traps now
        // Cats
        MapLocation catLoc = null, catAttack = null;
        int distCat = 1000000;
        for (RobotInfo robot:nearbyRobots) if (robot.getType() == UnitType.CAT) catLoc = robot.getLocation();
        for (MapLocation cand:rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),8)) {
            if (catLoc != null && rc.canPlaceCatTrap(cand)) {
                int dist = cand.distanceSquaredTo(catLoc);
                if (dist < distCat) {
                    distCat = dist;
                    catAttack = cand;
                }
            }
            // also eat cheese :)
            if (rc.canPickUpCheese(cand)) {
                rc.pickUpCheese(cand);
            }
        }
        if (rc.getRoundNum() - lastCatTrap >= catSpacing && catAttack != null && rc.canPlaceCatTrap(catAttack)) {
            rc.placeCatTrap(catAttack);
            lastCatTrap = rc.getRoundNum();
        }
        // Rats
        MapLocation bestTrap = null;
        int sumDistance = 100000000, enemies = 0;
        for (RobotInfo robot: enemyRobots) enemies ++;
        for (MapLocation cand:rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),8)) if (rc.canPlaceRatTrap(cand)) {
            int currDistance = 0;
            for (RobotInfo robot: enemyRobots) {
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
        if (ptr > 0) {
            // Can build something
            int choice = rng.nextInt(ptr);
            if (rc.getGlobalCheese() - rc.getCurrentRatCost() > safeCheeseReserve && rc.canBuildRat(poss[choice])) {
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
            for (RobotInfo robot:nearbyRobots) {
                int penalty = Math.max(0, 6 - (curr.distanceSquaredTo(robot.getLocation()) / 5));
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        currScore += 15*penalty;
                    } else {
                        currScore += 2*penalty;
                    }
                } else if (robot.getType() == UnitType.CAT) {
                    currScore += 100*penalty;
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
        for (RobotInfo robot : enemyRobots) if (rc.canAttack(robot.location)) {
            rc.attack(robot.location);
        }
    }
}
