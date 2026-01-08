package economybot;

import battlecode.common.*;
import economybot.Roles.Bodyguard;
import scala.Console;
import economybot.Utils.*;
import economybot.Roles.Miner;

import java.awt.*;

public class Baby extends Globals {
    static MapLocation spawn = null;
    static MapLocation rush = null;
    static MapLocation approx = null;
    static int turnsStuck = 0;
    static int bestDist;
    static int approxRound = 0;
    static int pray = 0;
    static boolean kingFound = false;
    static boolean miner = false;

    public static boolean wantToTurn () { return !kingFound;}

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
                pray = rng.nextInt(3);
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x - 1, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y - 1);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x - 1, mapHeight - spawn.y - 1);
                }
                bestDist = rc.getLocation().distanceSquaredTo(rush);
            }
            if (!kingFound && (rc.getLocation().isWithinDistanceSquared(rush, 2))) {
                turnsStuck = 0;
                pray = (pray+1)%3;
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x - 1, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y - 1);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x - 1, mapHeight - spawn.y - 1);
                }
                bestDist = rc.getLocation().distanceSquaredTo(rush);
            }
            if (!kingFound && approx != null && rc.getLocation().isWithinDistanceSquared(approx, 2)) {
                approx = new MapLocation(approx.x + rng.nextInt()%3, approx.y + rng.nextInt()%3);
            }
            if (!kingFound && (rc.getLocation().isWithinDistanceSquared(rush, 2) || turnsStuck > 19)) {
                turnsStuck = 0;
                pray = (pray+1)%3;
                if (pray == 0) {
                    rush = new MapLocation(mapWidth - spawn.x - 1, spawn.y);
                } else if (pray == 1) {
                    rush = new MapLocation(spawn.x, mapHeight - spawn.y - 1);
                } else {
                    rush = new MapLocation(mapWidth - spawn.x - 1, mapHeight - spawn.y - 1);
                }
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

            // first attack king

            // Attack.trapKing(rc);
             Attack.attackKing();
//            Attack.trapBaby(rc);
//            Attack.attackBaby(rc);

        }
    }
}
