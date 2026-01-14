package buttercontrol.Utils;

import buttercontrol.Utils.BellmanFordNavigator;
import buttercontrol.Utils.BugNavigator;
import buttercontrol.Utils.Globals;
import buttercontrol.Utils.Vision;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class Navigator extends Globals {
    private static MapLocation currentTarget;

    private static int minDistanceToTarget;
    private static MapLocation closestPositionToTarget;
    private static int roundsSinceMovingCloserToTarget;

    public static void moveTo(MapLocation target, boolean canTurn) throws GameActionException {
        if (!rc.isMovementReady() || cantMove) return;
        MapLocation myLocation = rc.getLocation();
        rc.setIndicatorLine(rc.getLocation(), target, 255, 0, 0);

        if (myLocation.equals(target)) {
            return;
        }


        if (currentTarget == null || currentTarget.distanceSquaredTo(target) > 2) {
            reset();
            closestPositionToTarget = rc.getLocation();
            minDistanceToTarget = rc.getLocation().distanceSquaredTo(target);
        } else if (!target.equals(currentTarget)) {
            int curDist = rc.getLocation().distanceSquaredTo(target);
            int closestDist = closestPositionToTarget.distanceSquaredTo(target);
            if (curDist < closestDist) {
                minDistanceToTarget = curDist;
                closestPositionToTarget = rc.getLocation();
                //roundsSinceMovingCloserToTarget = 0;
            } else
                minDistanceToTarget = closestDist;
        }

        currentTarget = target;

        /*
        MapLocation nextLocation = myLocation.add(myLocation.directionTo(target));
        if (rc.canSenseLocation(nextLocation) && rc.senseMapInfo(nextLocation).isDam()) {
            return;
        }
        */

        int distanceToTarget = myLocation.distanceSquaredTo(target);
        if (distanceToTarget < minDistanceToTarget) {
            minDistanceToTarget = distanceToTarget;
            closestPositionToTarget = myLocation;
            roundsSinceMovingCloserToTarget = 0;
        } else {
            roundsSinceMovingCloserToTarget++;
        }

        if (roundsSinceMovingCloserToTarget < 3) {
            Direction bellmanFordDirection =
                    catLoc == null ?
                            BellmanFordNavigator.getBestDirection(target) :
                            BellmanFordNavigatorCat.getBestDirection(target);
            if (bellmanFordDirection != null) {
                MapLocation bellmanFordLocation = rc.adjacentLocation(bellmanFordDirection);
                if (rc.canRemoveDirt(bellmanFordLocation)) {
                    rc.removeDirt(bellmanFordLocation);
                    buttercontrol.Utils.Vision.digDirt(bellmanFordLocation);
                }
                if (rc.canMove(bellmanFordDirection)) {
                    if (canTurn && rc.canTurn()) {
                        buttercontrol.Utils.Vision.turn(bellmanFordDirection);
                        //Vision.lookAround();
                    }
                    if (rc.canMove(bellmanFordDirection)) {
                        rc.move(bellmanFordDirection);
                        Vision.lookAround();
                    }
                }

                //Logger.log("bf " + bellmanFordDirection);
                return;
            } else {
                //Logger.log("bf null");
            }
        } else {
            //Logger.log("bf n/a");
        }

        if (!rc.isMovementReady()) {
            return;
        }

        buttercontrol.Utils.BugNavigator.moveTo(target, canTurn);
    }

    public static void reset() {
        currentTarget = null;

        roundsSinceMovingCloserToTarget = 0;

        BugNavigator.reset();
    }
}