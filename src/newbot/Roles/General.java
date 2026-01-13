package newbot.Roles;

import newbot.King;
import newbot.Utils.*;
import battlecode.common.*;

public class General extends Globals {
    public static boolean makeGeneral () throws GameActionException {
        MapLocation bestLoc = null;
        int bestID = rc.getID();
        for (Message msg: rc.readSqueaks(rc.getRoundNum()-1)) {
            if (msg.getBytes() == -1) {
                if (msg.getSenderID() <= bestID) {
                    bestID = msg.getSenderID();
                    bestLoc = msg.getSource();
                }
            }
        }
        for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
            if (msg.getBytes() == -1) {
                if (msg.getSenderID() <= bestID) {
                    bestID = msg.getSenderID();
                    bestLoc = msg.getSource();
                }
            }
        }
        if (bestID == rc.getID()) {
            if (closestKing != null && rc.getLocation().distanceSquaredTo(closestKing) <= 13)
                Navigator.moveTo(closestOnMap(rc.getLocation().add(closestKing.directionTo(rc.getLocation()))), true);
            /*
            else if (closestKing != null)
                Navigator.moveTo(closestKing, true);
             */
        } else {
            Navigator.moveTo(bestLoc, true);
        }
        if (rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            Comms.init();
            Comms.startTurn();
            return true;
        }
        Comms.squeakGeneral();
        return false;
    }

    static Direction travelDirection;

    public static void moveSafety (Direction prio) throws GameActionException {
        // find the place with the minimum penalty
        Direction best = null;
        int bestScore = 100000000;

        for (Direction dir : directions) if (rc.canMove(dir)) {
            // get the score
            MapLocation curr = rc.getLocation().add(dir);
            int currScore = dir.equals(prio) ? -50 : 0;

            for (RobotInfo robot : nearbyRobots) {
                int penalty = Math.max(0, 6 - (curr.distanceSquaredTo(robot.getLocation()) / 5));
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (robot.getTeam() != rc.getTeam()) {
                        currScore += 150 * penalty;
                    } else {
                        currScore -= (robot.getRawCheeseAmount()) * penalty;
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
            //travelDirection = best;
            rc.move(best);
        }
    }

    public static void run () throws GameActionException {
        boolean hasEnemy = rc.senseNearbyRobots(-1, opponentTeam).length > 0;
        MapLocation prev = rc.getLocation();
        int[] possible = Symmetry.getPossibleSymmetries();
        MapLocation target = Symmetry.symmetricallyOpposite(prev, possible[possible.length-1]);
        rc.setIndicatorDot(target, 0, 255, 255);
        travelDirection = prev.directionTo(target);
        moveSafety(prev.directionTo(target));
        //if (!prev.equals(rc.getLocation())) travelDirection = prev.directionTo(rc.getLocation());
        Comms.setGeneralDirection(travelDirection);
        hasEnemy = hasEnemy || rc.senseNearbyRobots(-1, opponentTeam).length > 0;
        for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
            if (msg.getBytes() == -2) {
                hasEnemy = true;
                break;
            }
        }
        for (Message msg: rc.readSqueaks(rc.getRoundNum()-1)) {
            if (msg.getBytes() == -2) {
                hasEnemy = true;
                break;
            }
        }
        if (hasEnemy) Comms.declareWar();
        else Comms.stopWar();
        King.spawnIf();



        for (MapLocation ml: rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 2)) {
            if (rc.canPickUpCheese(ml)) {
                rc.pickUpCheese(ml);
                break;
            }
        }



    }
}
