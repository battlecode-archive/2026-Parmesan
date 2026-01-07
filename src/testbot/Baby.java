package testbot;

import battlecode.common.*;
import scala.Console;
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
            Direction dir = Vision.bestTurn();
            rc.turn(dir);
            Vision.lookAround();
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
            Navigator.moveTo(rush);

            // first attack king

            // Attack.trapKing(rc);
             Attack.attackKing(rc);
//            Attack.trapBaby(rc);
//            Attack.attackBaby(rc);








            if (rc.getGlobalCheese()< rc.getRawCheese()*10){
                //go back to king

            }
        }
    }
}
