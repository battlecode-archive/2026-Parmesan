package buttercontrol;

import battlecode.common.*;
import buttercontrol.Utils.Comms;
import buttercontrol.Utils.Globals;
import buttercontrol.Roles.Rush;
import buttercontrol.Utils.Vision;
import buttercontrol.Utils.Attack;

public class King extends Globals {

    static int lastCatTrap = -5;
    static int lastRatTrap = -5;

    // SPAWNING ------------------------------------------------------------ //

    public static void spawn() throws GameActionException {
        MapLocation kingLoc = rc.getLocation();
        MapLocation[] spawnPositionCandidates = new MapLocation[17];
        int spdSize = 0;

        // possible spawning locs
        MapLocation cand = new MapLocation(kingLoc.x - 2, kingLoc.y - 2);
        for (int dirIndex = 0; dirIndex < 7; dirIndex += 2) {
            for (int i = 0; i < 4; i++) {
                if (isOnMap(cand) && rc.canBuildRat(cand)) {
                    rc.setIndicatorDot(cand, 255, 255, 255);
                    spawnPositionCandidates[spdSize++] = cand;
                }
                cand = cand.add(directions[dirIndex]);
            }
        }

        if (spdSize > 0) {
            // build facing centre
            if (Rush.spawnLoc == null) Rush.spawnLoc = rc.getLocation();
            MapLocation target = Rush.newRush(true), todo = null;
            int bestDist = 1000000;

            for (int i = 0; i < spdSize; i++) {
                // value of building here
                if (spawnPositionCandidates[i].distanceSquaredTo(target) < bestDist) {
                    bestDist = spawnPositionCandidates[i].distanceSquaredTo(target);
                    todo = spawnPositionCandidates[i];
                }
            }
            rc.buildRat(todo);
        }
    }

    public static int spawnAmountThreshold() {
        // return safeCheeseReserve;

        int res = rc.getCurrentRatCost() * (20 - (15*rc.getRoundNum()/2000));

        // should it be dependent on map size?
        // maybe smaller map = lower threshold -> rush

        return res;
    }

    public static int insaneSpawnAmountThreshold() {
        return rc.getCurrentRatCost() * 30;
    }

    public static void spawnIf() throws GameActionException {
        if (rc.getGlobalCheese() - rc.getCurrentRatCost() > spawnAmountThreshold() || (rc.getGlobalCheese() >= minCheese && rc.getCurrentRatCost() < (minNumberRats/4)*10+10)) {
            if (rc.getCurrentRatCost() < (maxNumberRats/4)*10+10 || rc.getGlobalCheese()-rc.getCurrentRatCost() > insaneSpawnAmountThreshold() || rc.getRoundNum() > endgame)
                spawn();
        }
    }

    // SURVIVAL ------------------------------------------------------------ //

    public static void moveSafety() throws GameActionException {
        // find the place with the minimum penalty
        Direction best = null;
        int bestScore = 100000000;

        for (Direction dir : directions) if (rc.canMove(dir)) {
            // get the score
            MapLocation curr = rc.getLocation().add(dir);
            int currScore = 0;

            for (RobotInfo robot : nearbyRobots) {
                int penalty = Math.max(0, 6 - (curr.distanceSquaredTo(robot.getLocation()) / 5));
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        currScore += 5000 * penalty;
                    } else {
                        currScore -= (20 + robot.getRawCheeseAmount()) * penalty;
                    }
                } else if (robot.getType() == UnitType.CAT) {
                    currScore += 100000 * penalty; // cat super scary
                }
            }

            if (currScore <= bestScore) {
                bestScore = currScore;
                best = dir;
            }
        }
        if (best != null && rc.canMove(best) && best != Direction.CENTER) {
            rc.move(best);
        }
    }

    public static void defendCats() throws GameActionException {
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
        if (rc.getRoundNum() - lastCatTrap >= catSpacing && catAttack != null && rc.canPlaceCatTrap(catAttack)) {
            rc.placeCatTrap(catAttack);
            lastCatTrap = rc.getRoundNum();
        }
    }

    public static void defendRats() throws GameActionException {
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
    }

    public static void run () throws GameActionException {

        // check for symmetry updates
        for (Message msg : rc.readSqueaks(-1)) {
            if (msg.getBytes() < 8 && (msg.getBytes() | symmetry) != symmetry) {
                symmetry |= msg.getBytes();
                Comms.updateSymmetry(symmetry);
            }
        }
        // if (rc.getRoundNum() % 100 == 0) System.out.println(symmetry);

        moveSafety();

        // collect cheese
        for (MapLocation loc : rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8)) {
            if (rc.canPickUpCheese(loc)) rc.pickUpCheese(loc);
        }

        defendCats();

        defendRats();

        spawnIf();

        // try to attack baby -> cat -> king
        if (!Attack.attackBaby()) {
            if (!Attack.attackCat()) {
                Attack.attackKing();
            }
        }
        // for (RobotInfo robot : enemyRobots) if (rc.canAttack(robot.location)) {
        //     rc.attack(robot.location);
        // }

        // send emergency signal
        if (rc.getRoundNum() >= endgame || (rc.getHealth() <= help2Health && enemyRobots.length >= help2Enemies)) {
            rc.writeSharedArray(60, 2);
        }
        else if (rc.getHealth() <= help1Health && enemyRobots.length >= help1Enemies) {
            rc.writeSharedArray(60, 1);
        }
        else {
            rc.writeSharedArray(60, 0);
        }
    }
}
