package OGattack;

import battlecode.common.*;
import OGattack.Utils.Comms;
import OGattack.Utils.Globals;
import OGattack.Roles.Rush;
import OGattack.Utils.Vision;

public class King extends Globals {
    static boolean builtRat;
    static int lastCatTrap = -5;
    static int lastRatTrap = -5;

    public static void run () throws GameActionException {
        // Check for symmetry updates
        for (Message msg:rc.readSqueaks(-1)) {
            if (msg.getBytes() < 8 && (msg.getBytes()|symmetry) != symmetry) {
                symmetry |= msg.getBytes();
                Comms.updateSymmetry(symmetry);
            }
        }
        if (rc.getRoundNum()%100 == 0) System.out.println(symmetry);
        builtRat = false;

        // Move first before building traps and dirt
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

        // Cats
        MapLocation catLoc = null, catAttack = null;
        int distCat = 1000000;
        for (RobotInfo robot: rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, Team.NEUTRAL)) catLoc = robot.getLocation();
        if (catLoc != null) {
            if (rc.isActionReady()) {
                MapLocation attempt = rc.getLocation().add(rc.getLocation().directionTo(catLoc));
                attempt = attempt.add(attempt.directionTo(catLoc));
                if (rc.canPlaceDirt(attempt)) {
                    rc.placeDirt(attempt);
                } else {
                    attempt = rc.getLocation().add(rc.getLocation().directionTo(catLoc)).add(rc.getLocation().directionTo(catLoc));
                    if (rc.canPlaceDirt(attempt)) {
                        rc.placeDirt(attempt);
                    }
                }
                // only place cat traps if cat is too close AHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHH
                for (MapLocation cand : rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8)) {
                    if (catLoc != null && rc.canPlaceCatTrap(cand)) {
                        int dist = cand.distanceSquaredTo(catLoc);
                        if (dist < distCat) {
                            distCat = dist;
                            catAttack = cand;
                        }
                    }
                }
            }
        }
        for (MapLocation cand: rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8)) {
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
        int sumDistance = 100000000;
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
        if (enemyRobots.length >= 1 && rc.getRoundNum() - lastRatTrap >= ratSpacing && bestTrap != null && rc.canPlaceRatTrap(bestTrap)) {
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
            // Build facing centre
            if (Rush.spawnLoc == null) Rush.spawnLoc = rc.getLocation();
            MapLocation target = Rush.newRush(true), todo = null;
            int bestDist = 1000000;
            for (int i = 0; i < ptr; i ++) {
                // Value of building here
                if (poss[i].distanceSquaredTo(target) < bestDist) {
                    bestDist = poss[i].distanceSquaredTo(target);
                    todo = poss[i];
                }
            }
            if (rc.getGlobalCheese() - rc.getCurrentRatCost() > safeCheeseReserve && todo != null && rc.canBuildRat(todo)) {
                rc.buildRat(todo);
            }
        }

        // try to attack any robot
        for (RobotInfo robot : enemyRobots) if (rc.canAttack(robot.location)) {
            rc.attack(robot.location);
        }

        // Send emergency signal
        if (rc.getRoundNum() >= endgame || (rc.getHealth() <= help2Health && enemyRobots.length >= help2Enemies)) {
            rc.writeSharedArray(60, 2);
        } else if (rc.getHealth() <= help1Health && enemyRobots.length >= help1Enemies) {
            rc.writeSharedArray(60, 1);
        } else {
            rc.writeSharedArray(60, 0);
        }
    }
}
