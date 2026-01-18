package testABtesttest;

import battlecode.common.*;
import testABtesttest.Utils.Comms;
import testABtesttest.Utils.Globals;
import testABtesttest.Roles.Rush;
import testABtesttest.Utils.Attack;
import testABtesttest.Utils.Symmetry;
import scala.Unit;

public class King extends Globals {

    static int lastCatTrap = -5;
    static int lastRatTrap = -5;

    // SPAWNING ------------------------------------------------------------ //

    public static void spawn() throws GameActionException {
        MapLocation kingLoc = rc.getLocation();
        MapLocation[] spawnPositionCandidates = new MapLocation[28];
        int spdSize = 0;

        // possible spawning locs
        for (MapLocation cand: rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 10)) {
            if (rc.onTheMap(cand) && rc.canBuildRat(cand)) {
                rc.setIndicatorDot(cand, 255, 255, 255);
                spawnPositionCandidates[spdSize++] = cand;
            }
        }

        if (spdSize > 0) {
            // build facing centre
            if (Rush.spawnLoc == null) Rush.spawnLoc = rc.getLocation();
            MapLocation target = Rush.getNewRushLocation(), todo = null;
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
        int res = rc.getCurrentRatCost() * 40;
        return res < doSpawnThreshold ? res : doSpawnThreshold;
    }

    public static void spawnIf() throws GameActionException {
        if ((rc.getGlobalCheese() - rc.getCurrentRatCost() > spawnAmountThreshold() || (rc.getGlobalCheese() >= minCheese && rc.getCurrentRatCost() < (minNumberRats/4)*10+10))) {
            if (rc.getCurrentRatCost() < (maxNumberRats/4)*10+10 || rc.getGlobalCheese()-rc.getCurrentRatCost() > insaneSpawnAmountThreshold() || rc.getRoundNum() > endgame)
                spawn();
        }
    }

    // SURVIVAL ------------------------------------------------------------ //

    static Direction lastDir = null;

    public static void moveSafety() throws GameActionException {
        if (rc.getRoundNum() == spawnRound) return;
        // find the place with the minimum penalty

        int[] score = {0, 0, 0, 0, 0, 0, 0, 0, 0};

        for (MapInfo mi: rc.senseNearbyMapInfos()) {
            Direction dir = rc.getLocation().directionTo(mi.getMapLocation());
            if (rc.canMove(dir)) {
                int penalty = 30 - (rc.getLocation().add(dir).distanceSquaredTo(mi.getMapLocation()));
                score[rc.getLocation().directionTo(mi.getMapLocation()).getDirectionOrderNum()] -= penalty < 0 ? 0 : penalty * mi.getCheeseAmount();
            }
        }

        for (Direction dir : Direction.DIRECTION_ORDER) if (rc.canMove(dir)) {
            int num = dir.getDirectionOrderNum();
            for (RobotInfo robot : nearbyRobots) {
                int penalty = 30 - (rc.getLocation().add(dir).distanceSquaredTo(robot.getLocation()));
                penalty = penalty < 0 ? 0 : penalty;
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        score[num] += 100000 * penalty;
                    } else {
                        score[num] -= (/*20 +*/ robot.getRawCheeseAmount()) * penalty * 20;
                    }
                } else if (robot.getType() == UnitType.CAT) {
                    score[num] += 1000000 * penalty; // cat super scary
                }
            }
        }

        String scores = "";
        for (int i = 0; i < 9; i++) scores += " "+String.valueOf(score[i]);
        rc.setIndicatorString(scores);

        int best = 1000000000;
        Direction dir = null;
        if (rc.canMove(Direction.DIRECTION_ORDER[0]) && score[0] < best) {
            best = score[0];
            dir = Direction.DIRECTION_ORDER[0];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[1]) && score[1] < best) {
            best = score[1];
            dir = Direction.DIRECTION_ORDER[1];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[2]) && score[2] < best) {
            best = score[2];
            dir = Direction.DIRECTION_ORDER[2];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[3]) && score[3] < best) {
            best = score[3];
            dir = Direction.DIRECTION_ORDER[3];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[4]) && score[4] < best) {
            best = score[4];
            dir = Direction.DIRECTION_ORDER[4];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[5]) && score[5] < best) {
            best = score[5];
            dir = Direction.DIRECTION_ORDER[5];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[6]) && score[6] < best) {
            best = score[6];
            dir = Direction.DIRECTION_ORDER[6];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[7]) && score[7] < best) {
            best = score[7];
            dir = Direction.DIRECTION_ORDER[7];
        }
        if (rc.canMove(Direction.DIRECTION_ORDER[8]) && score[8] < best) {
            best = score[8];
            dir = Direction.DIRECTION_ORDER[8];
        }
        if (dir != null && !Direction.CENTER.equals(dir)) {
            if (rc.canMove(dir)) rc.move(dir);
            if (enemyRobots.length == 0 && catLoc == null)
                lastDir = dir;
            else
                lastDir = null;
        }  else {
            boolean doMove = true;
            MapInfo mi[] = rc.senseNearbyMapInfos();
            for (int i = 0; i < mi.length; i++) if (mi[i].hasCheeseMine()) doMove = false;
            if (doMove && lastDir != null && rc.canMove(lastDir))
                rc.move(lastDir);
        }
    }

    public static int[] catID = new int[20];
    public static int[] lastSense = new int[20];

    public static void defendCats() throws GameActionException {
        // If a cat repeatedly bothers us
        int period = 2005;
        RobotInfo worstCat = null;
        for (RobotInfo bot:nearbyRobots) if (rc.getRoundNum()%4 == 0 && bot.getType() == UnitType.CAT) {
            boolean newCat = true;
            for (int i = 0; i < 20; i ++) if (catID[i] == bot.getID()){
                newCat = false;
                int diff = rc.getRoundNum() - lastSense[i];
                lastSense[i] = rc.getRoundNum();
                if (diff < period) {
                    period = diff;
                    worstCat = bot;
                }
                break;
            }
            if (newCat) {
                for (int i = 0; i < 20; i ++) if (catID[i] == 0) {
                    catID[i] = bot.getID();
                    lastSense[i] = rc.getRoundNum();
                    break;
                }
            }
        }
        int currentTarget = rc.readSharedArray(62);
        // check when the current target was last seen
        int roundsSince = 200;
        for (int i = 0; i < 20; i ++) if (catID[i] == currentTarget) {
            roundsSince = rc.getRoundNum() - lastSense[i];
            break;
        }
        if (rc.getRoundNum() > 200 && period < 80 && roundsSince > 80 && worstCat != null) {
            // Update with another cat to hunt
            Comms.alertHunters(worstCat);
            System.out.println("Everyone go kill cat id " + worstCat.getID());
        } else if (roundsSince > 80) {
            if (rc.readSharedArray(62) > 0) {
                rc.writeSharedArray(62, 0);
                System.out.println("Every stop killing cat id " + rc.readSharedArray(62));
            }
        }
        MapLocation catAttack = null;
        int distCat = 1000000;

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


    public static void tryAttack () throws GameActionException {
        MapLocation[] close = rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8);
        for (int i = 0; i < close.length; i++) if (rc.canAttack(close[i])) {
            rc.attack(close[i]);
            return;
        }
    }

    public static void defendRats() throws GameActionException {
        // Only place traps underneath rats
        int minHealth = 120;
        RobotInfo weak = null;
        for (RobotInfo bot:enemyRobots) if (rc.getLocation().distanceSquaredTo(bot.getLocation()) <= 8) {
            if (bot.getHealth() < minHealth) {
                minHealth = bot.getHealth();
                weak = bot;
            }
        }
        if (weak != null && rc.isActionReady()) {
            if (minHealth < 15) {
                // snipe
                int cheeseBoost = 0;
                if (minHealth == 11) cheeseBoost = 1;
                else if (minHealth == 12) cheeseBoost = 2;
                else if (minHealth == 13) cheeseBoost = 5;
                else if (minHealth == 14) cheeseBoost = 10;
                cheeseBoost = Math.min(cheeseBoost, rc.getGlobalCheese());
                if (rc.canAttack(weak.getLocation(), cheeseBoost)) rc.attack(weak.getLocation(), cheeseBoost);
            } else {
                // trap them
                if (rc.canPlaceRatTrap(weak.getLocation())) rc.placeRatTrap(weak.getLocation());
            }
        }

        if (rc.senseNearbyRobots(-1, myTeam).length <= enemyRobots.length && enemyRobots.length > 0) {
            int sumX = 0, sumY = 0;
            for (int i = 0; i < enemyRobots.length; i++) {
                sumX += enemyRobots[i].location.x;
                sumY += enemyRobots[i].location.y;
            }

            sumX = (sumX + (newestSqueaks.length + 1) / 2) / (newestSqueaks.length + 1);
            sumY = (sumY + (newestSqueaks.length + 1) / 2) / (newestSqueaks.length + 1);

            int bestScore = 10000000;
            MapLocation bestLocation = null;

            MapLocation[] nearbyLocations = rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8);

            MapLocation centroid = new MapLocation(sumX, sumY);

            for (int i = 0; i < nearbyLocations.length; i++) if (rc.canBuildRat(nearbyLocations[i])) {
                int score = nearbyLocations[i].distanceSquaredTo(centroid);
                for (int j = 0; j < enemyRobots.length; j++) {
                    if (nearbyLocations[i].distanceSquaredTo(enemyRobots[j].location) <= 8) {
                        score += 100000;
                        break;
                    }
                }
                if (score < bestScore) {
                    bestScore = score;
                    bestLocation = nearbyLocations[i];
                }
            }

            if (bestLocation != null) rc.buildRat(bestLocation);

        }

    }

    public static void tryDigDirt () throws GameActionException {
        if (catLoc != null) return;
        MapLocation[] mls = rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 8);
        for (int i = 0; i < mls.length; i++) {
            if (rc.canRemoveDirt(mls[i])) {
                rc.removeDirt(mls[i]);
                break;
            }
        }
    }

    public static void run() throws GameActionException {

        // symmetry
        Symmetry.updateSymmetryFromGlobal();
        // if (rc.getRoundNum() != 1) Symmetry.updateNearbySymmetry(); // it's bytecode exceeding really bad :(
        Symmetry.hearNearbySymmetrySqueaks();

        // write to global
        if (Comms.getSymmetry() != Symmetry.symm) {
            Comms.updateSymmetry(Symmetry.symm);
        }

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

        //tryDigDirt();

        tryAttack();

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

        Comms.squeakEnemies();

    }
}
