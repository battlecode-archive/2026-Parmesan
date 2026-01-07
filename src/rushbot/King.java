package rushbot;

import battlecode.common.*;
import rushbot.Utils.*;

public class King extends Globals {
    static boolean builtRat;

    public static void setBodyguard(int id) throws GameActionException {
        int a = (id >> 10);
        int b = id - (a << 10);
        rc.writeSharedArray(0, a);
        rc.writeSharedArray(1, b);
    }

    public static void run () throws GameActionException {
        // Find the id of it's bodyguard
        int bodyguard = getBodyguard();
        boolean foundBodyguard = false;
        for (RobotInfo bot:nearbyRobots) if (bot.getID() == bodyguard) {
            foundBodyguard = true;
        }
        builtRat = false;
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
//                rc.buildRat(poss[choice]);
            }
        }
        // Find the place with the minimum penalty
        Direction best = null;
        int score = 10000000;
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
        if (best != null && rc.canMove(best) && (rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, myTeam).length != nearbyRobots.length+(builtRat ? 1 : 0) || rc.getRoundNum() > 80) && best != Direction.CENTER) {
            rc.move(best);
        }
    }
}
