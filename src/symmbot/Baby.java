package symmbot;

import battlecode.common.*;
import scala.Console;
import symmbot.Utils.*;
import symmbot.Roles.Miner;

import java.awt.*;

public class Baby extends Globals {
    static MapLocation spawn = null;
    static MapLocation rush = null;
    static MapLocation approx = null;
    static int turnsStuck = 0;
    static int bestDist;
    static int approxRound = 0;
    static boolean kingFound = false;
    static boolean miner = false;
    static boolean triedSym = false;

    public static MapLocation legal(MapLocation loc) {
        int x = loc.x, y = loc.y;
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x >= mapWidth) x = mapWidth-1;
        if (y >= mapHeight) y = mapHeight-1;
        return new MapLocation(x, y);
    }

    public static MapLocation newRush() throws GameActionException {
        int knownSym = rc.readSharedArray(10);
        MapLocation[] todo = new MapLocation[3];
        int ptr = 0;
        int X = rc.getMapWidth()-1, Y = rc.getMapHeight()-1;
        if ((knownSym&1) == 0) {
            // horizontal
            todo[ptr++] = new MapLocation(spawn.x, Y-spawn.y);
        }
        if ((knownSym&2) == 0) {
            // vertical
            todo[ptr++] = new MapLocation(X-spawn.x, spawn.y);
        }
        if ((knownSym&4) == 0) {
            // rotational
            todo[ptr++] = new MapLocation(X-spawn.x, Y-spawn.y);
        }
        int pray = rng.nextInt(ptr);
        if (triedSym) {
            MapLocation bruh = todo[pray];
            return legal(new MapLocation(bruh.x + rng.nextInt()%20, bruh.y + rng.nextInt()%20));
        }
        triedSym = true;
        return todo[pray];
    }

    public static void run () throws GameActionException {
        if (spawn == null) {
            spawn = rc.getLocation();
            int bots = 4*((rc.getCurrentRatCost()/10) - 1);
            if (bots > attackerNumber && rc.getID()%2 == 0) {
                miner = true;
            }
        }
        if (miner) {
            Miner.run();
            return;
        }

        if (rc.canTurn()) {
            for (RobotInfo ri : nearbyRobots) {
                if (ri.getTeam() == opponentTeam && ri.getType() == UnitType.RAT_KING) {
                    kingFound = true;
                    Direction dir = rc.getLocation().directionTo(ri.location);
                    Vision.turn(dir);
                    break;
                }
            }
        }

        if (true) {
            // guess symmetry
            if (rush == null) {
                rush = newRush();
                bestDist = rc.getLocation().distanceSquaredTo(rush);
            }
            if (!kingFound && (rc.getLocation().isWithinDistanceSquared(rush, 2))) {
                turnsStuck = 0;
                rush = newRush();
                bestDist = rc.getLocation().distanceSquaredTo(rush);
            }
            if (!kingFound && approx != null && rc.getLocation().isWithinDistanceSquared(approx, 2)) {
                approx = legal(new MapLocation(approx.x + rng.nextInt()%10, approx.y + rng.nextInt()%10));
            }
            if (!kingFound && (rc.getLocation().isWithinDistanceSquared(rush, 2) || turnsStuck > 19)) {
                turnsStuck = 0;
                rush = newRush();
                bestDist = rc.getLocation().distanceSquaredTo(rush);
            }
            // if it can see the enemy king, direct it towards it
            for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam()) {
                if (robot.getType() == UnitType.RAT_KING) {
                    rush = robot.getLocation();
                    kingFound = true;
                    break;
                }
            }
            // read the sqeauks
            for (Message message:rc.readSqueaks(-1)) {
                int m = message.getBytes();
                int r = m/10000;
                int x = (m%10000)/100;
                int y = m%100;
                if (r > approxRound) {
                    approxRound = r;
                    approx = new MapLocation(x, y);
                }
            }
            if (kingFound) {
                int msg = 10000*(rc.getRoundNum() + 20) + 100*rush.x + rush.y;
                rc.squeak(msg);
            } else if (approx != null) {
                int msg = 10000*approxRound + 100*approx.x + approx.y;
                rc.squeak(msg);
            }
            // no need to return, should be suicidal
            if (rush != null) {
                if (kingFound) Navigator.moveTo(rush, false);
                else if (approx != null) Navigator.moveTo(approx, true);
                else {
                    Navigator.moveTo(rush, true);
                    int newDist = rc.getLocation().distanceSquaredTo(rush);
                    if (newDist < bestDist) {
                        bestDist = newDist;
                        turnsStuck = 0;
                    } else turnsStuck++;
                }
            }


            // Attack.trapKing(rc);
             Attack.attackKing();
//            Attack.trapBaby(rc);
//            Attack.attackBaby(rc);

        }
    }
}
