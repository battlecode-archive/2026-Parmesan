package testbot;

import battlecode.common.*;
import testbot.Utils.*;

public class King extends Globals {
    static boolean builtRat;

    public static MapLocation tryDirection (Direction dir) {
        return rc.getLocation().add(dir);
    }

    public static void run () throws GameActionException {
        builtRat = false;
        System.out.println(rc.getGlobalCheese());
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
            if (rc.getGlobalCheese() > 500 && rc.canBuildRat(poss[choice])) {
                rc.buildRat(poss[choice]);
            }
        }
        // Find the place with the minimum penalty
        Direction best = null;
        int score = 10000000;
        for (Direction dir:directions) if (rc.canMove(dir)) {
            // get the score
            MapLocation curr = rc.getLocation().add(dir);
            int currScore = 0;
            boolean debug = false;
            for (RobotInfo robot:nearbyRobots) {
                int penalty = Math.max(0, 6 - (curr.distanceSquaredTo(robot.getLocation()) / 5));
                if (robot.getType() == UnitType.CAT) {
                    currScore += 100*penalty;
                    debug = true;
                }
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        currScore += 15*penalty;
                    } else {
                        currScore -= 10*penalty;
                    }
                }
            }
            if (debug) {
                rc.setIndicatorString("current score is " + currScore + " want to get to " + score);
                System.out.println("current score is " + currScore + " want to get to " + score);
            }
            if (currScore <= score) {
                score = currScore;
                best = dir;
            }
        }
        System.out.println('a');
        System.out.println(nearbyRobots.length);
        System.out.println(rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, myTeam).length);
        if (best != null && rc.canMove(best) && (rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, myTeam).length != nearbyRobots.length+(builtRat ? 1 : 0) || rc.getRoundNum() > 80) && best != Direction.CENTER) {
            rc.move(best);
        }
    }
}
