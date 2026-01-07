package rushbot;

import battlecode.common.*;
import scala.Console;
import rushbot.Utils.*;

import java.awt.*;

public class Baby extends Globals {
    static MapLocation spawn = null;
    static MapLocation rush = null;
    static int pray = 0;
    static boolean kingFound = false;
    static boolean original;

    public static boolean wantToTurn () { return !kingFound;}

    public static void run () throws GameActionException {
        if (spawn == null) {
            original = rc.getRoundNum() < 14;
            spawn = rc.getLocation();
        }


        if (rc.isTurningReady()) {
            for (RobotInfo ri: nearbyRobots) {
                if (ri.getTeam() == opponentTeam && ri.getType() == UnitType.RAT_KING) {
                    kingFound = true;
                    Direction dir = rc.getLocation().directionTo(ri.location);
                    rc.turn(dir);
                    Vision.lookAround();
                    break;
                }
            }
            if (wantToTurn()) {
                Direction dir = Vision.bestTurn();
                rc.turn(dir);
                Vision.lookAround();
            }
        }


        if (true) {
            // guess symmetry
            if (rush == null) {
                pray = rng.nextInt(3);
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x, mapHeight - spawn.y);
                }
            }
            if (!kingFound && rc.getLocation().isWithinDistanceSquared(rush, 2)) {
                pray = (pray+1)%3;
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x, mapHeight - spawn.y);
                }
            }
            if (!kingFound && rc.getLocation().isWithinDistanceSquared(rush, 2)) {
                pray = (pray+1)%3;
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x, mapHeight - spawn.y);
                }
            }
            // if it can see the enemy king, direct it towards it
            for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                if (robot.getType() == UnitType.RAT_KING) {
                    rush = robot.getLocation();
                    kingFound = true;
                    break;
                }
            }
            // no need to return, should be suicidal
            Navigator.moveTo(rush);

            // first attack king

            // Attack.trapKing(rc);
             Attack.attackKing();
//            Attack.trapBaby(rc);
//            Attack.attackBaby(rc);








            if (rc.getGlobalCheese()< rc.getRawCheese()*10){
                //go back to king

            }
        }
    }
}
