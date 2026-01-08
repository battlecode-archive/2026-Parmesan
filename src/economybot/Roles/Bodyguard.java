package economybot.Roles;

import battlecode.common.*;
import economybot.Utils.*;

public class Bodyguard extends Globals {
    static MapLocation king = null;

    public static void run () throws GameActionException {
        // Search for king location
        king = closestKing();
        if (king == null) king = rc.getLocation();
        rc.setIndicatorDot(rc.getLocation(), 0, 255, 0);
        if (rc.getLocation().distanceSquaredTo(king) > 15) Navigator.moveTo(king, true);
        if (rc.isTurningReady() && rng.nextInt(4) == 0) {
            Vision.turn(directions[rng.nextInt(8)]);
        }
        MapLocation maploc = null;
        int dist = 100;
        for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam() && robot.getType() == UnitType.BABY_RAT) {
            int d = rc.getLocation().distanceSquaredTo(robot.getLocation());
            if (d < dist) {
                dist = d;
                maploc = robot.getLocation();
            }
        }
        if (maploc != null) rc.setIndicatorDot(maploc, 255, 0, 0);
        if (maploc != null && rc.isActionReady()) {
            if (rc.canAttack(maploc)) {
                rc.attack(maploc);
                // kite backwards
                Direction dir = rc.getLocation().directionTo(maploc).opposite();
                if (rc.canMove(dir)) rc.move(dir);
                dir = dir.rotateLeft();
                if (rc.canMove(dir)) rc.move(dir);
                dir = dir.rotateRight();
                dir = dir.rotateRight();
                if (rc.canMove(dir)) rc.move(dir);
            } else {
                Direction dir = rc.getLocation().directionTo(maploc);
                if (rc.canMove(dir)) rc.move(dir);
                dir = dir.rotateLeft();
                if (rc.canMove(dir)) rc.move(dir);
                dir = dir.rotateRight();
                dir = dir.rotateRight();
                if (rc.canMove(dir)) rc.move(dir);
                if (rc.canAttack(maploc)) rc.attack(maploc);
            }
        }
    }
}
