package KingRushKing.Roles;

import KingRushKing.Utils.Globals;
import KingRushKing.Utils.Movement;
import KingRushKing.Utils.Navigator;
import KingRushKing.Utils.Vision;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class Slave extends Globals {
    static MapLocation king;
    public static void run () throws GameActionException {
        king = closestKing();
        if (catLoc == null) {
            Movement.circle(king);
            return;
        }
        Direction dir1 = king.directionTo(catLoc);
        Direction dir2 = king.add(dir1).directionTo(catLoc);
        MapLocation attempt = king.add(dir1).add(dir2);
        attempt = attempt.add(attempt.directionTo(catLoc));
        if (rc.canTurn()) {
            Vision.turn(rc.getLocation().directionTo(catLoc));
        }
        if (Vision.isDirt(attempt)) {
            dir2 = dir2.rotateLeft();
            attempt = king.add(dir1).add(dir2);
            if (Vision.isDirt(attempt)) {
                dir2 = dir2.rotateRight().rotateRight();
                attempt = king.add(dir1).add(dir2);
            }
        }
        if (rc.getLocation() == attempt) {
            Movement.circle(king);
        } else if (!rc.getLocation().isWithinDistanceSquared(attempt, 2))
            Navigator.moveTo(attempt, false);
        if (rc.canPlaceDirt(attempt)) {
            rc.placeDirt(attempt);
            Vision.placeDirt(attempt);
        }
    }
}
