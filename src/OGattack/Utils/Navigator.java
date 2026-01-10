package OGattack.Utils;

import OGattack.Utils.BellmanFordNavigator;
import OGattack.Utils.BugNavigator;
import OGattack.Utils.Globals;
import OGattack.Utils.Vision;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class Navigator extends Globals {
    private static MapLocation currentTarget;

    private static int minDistanceToTarget;
    private static int roundsSinceMovingCloserToTarget;

    public static void moveTo(MapLocation target, boolean canTurn) throws GameActionException {
        MapLocation myLocation = rc.getLocation();
        rc.setIndicatorLine(rc.getLocation(), target, 255, 0, 0);

        if (myLocation.equals(target)) {
            return;
        }


        if (currentTarget == null || currentTarget.distanceSquaredTo(target) > 2) {
            reset();
        }
        if (!target.equals(currentTarget)) {
            minDistanceToTarget = rc.getLocation().distanceSquaredTo(target);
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
            roundsSinceMovingCloserToTarget = 0;
        } else {
            roundsSinceMovingCloserToTarget++;
        }

        if (roundsSinceMovingCloserToTarget < 3) {
            Direction bellmanFordDirection = BellmanFordNavigator.getBestDirection(target);
            if (bellmanFordDirection != null) {
                MapLocation bellmanFordLocation = rc.adjacentLocation(bellmanFordDirection);
                if (rc.canRemoveDirt(bellmanFordLocation)) {
                    rc.removeDirt(bellmanFordLocation);
                    OGattack.Utils.Vision.digDirt(bellmanFordLocation);
                }
                if (rc.canMove(bellmanFordDirection)) {
                    if (canTurn && rc.canTurn()) {
                        OGattack.Utils.Vision.turn(bellmanFordDirection);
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

        OGattack.Utils.BugNavigator.moveTo(target, canTurn);
    }

    public static void reset() {
        currentTarget = null;

        roundsSinceMovingCloserToTarget = 0;

        BugNavigator.reset();
    }
}