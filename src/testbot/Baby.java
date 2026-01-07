package testbot;

import battlecode.common.*;
import testbot.Utils.*;

import java.awt.*;

public class Baby {
    static MapLocation spawn = null;
    static MapLocation rush = null;
    static boolean original;

    public static boolean wantToTurn (RobotController rc) { return true;}

    public static void run (RobotController rc) throws GameActionException {
        if (spawn == null) {
            original = rc.getRoundNum() < 14;
            spawn = rc.getLocation();
        }

        if (rc.isTurningReady() && wantToTurn(rc)) {
            Direction dir = Vision.bestTurn(rc);
            rc.turn(dir);
        }

        if (true) {
            // guess symmetry
            if (rush == null) {
                int pray = Helper.rng.nextInt(3);
                if (pray == 0) {
                    rush = new MapLocation(Helper.width - spawn.x, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, Helper.height - spawn.y);
                } else {
                    rush = new MapLocation(Helper.width - spawn.x, Helper.height - spawn.y);
                }
            }
            // if it can see the enemy king, direct it towards it
            for (RobotInfo robot:Helper.nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                if (robot.getType() == UnitType.RAT_KING) {
                    rush = robot.getLocation();
                    break;
                }
            }
            // no need to return, should be suicidal
            Pathfind.bug(rc, rush);
            // first attack king
            for (RobotInfo robot:Helper.nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                if (robot.getType() == UnitType.RAT_KING) {
                    rc.setIndicatorString("want to attack rat king");
                    if (rc.canAttack(robot.getLocation())) rc.attack(robot.getLocation());
                }
            }
            // now attack baby rats
            for (RobotInfo robot:Helper.nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                if (robot.getType() == UnitType.BABY_RAT) {
                    if (rc.canAttack(robot.getLocation())) rc.attack(robot.getLocation());
                }
            }
            rc.setIndicatorString("Want to rush to " + rush);
        }
    }
}
