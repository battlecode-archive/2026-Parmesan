package attack2;

import battlecode.common.*;
import attack2.Roles.Miner;
import attack2.Roles.Rush;
import attack2.Utils.*;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static boolean explorer = false;
    static int catSeen = 0;
    public static int privateSym = 0;

    public static void run () throws GameActionException {
        for (RobotInfo ri : rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, Team.NEUTRAL)) {
            if (rc.getLocation().isWithinDistanceSquared(ri.location, ri.getType().visionConeRadiusSquared, ri.getDirection(), ri.getType().visionConeAngle)) {
                catSeen = 12;
                break;
            }
        }
        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();

            if (rc.getID() % 4 == 0) {
                explorer = true;
            }
        }

        // check for emergency mode
        if (rc.readSharedArray(60) > 0 && rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            return;
        }

        Attack.attack(rc);
        if (catSeen > 0) {
            // try to evade the cat
            Rush.run(spawn);
            catSeen--;
        } else if (Miner.shouldBeMiner()) {
            Miner.run();
        } else if (explorer) {
            Movement.explore();
        } else {
            Rush.run(spawn);
        }

        // Return the symmetry that we have discovered
        // try to convey some symmetry to the king
        int X = mapWidth-1, Y = mapHeight-1;
        for (MapInfo map:surroundings) {
            MapLocation m = map.getMapLocation();
            if (map.hasCheeseMine()) {
                if (Vision.lastSeen[m.x][Y-m.y] > 0) {
                    if (!Vision.isMine(new MapLocation(m.x, Y-m.y))) privateSym |= 1;
                }
                if (Vision.lastSeen[X-m.x][m.y] > 0) {
                    if (!Vision.isMine(new MapLocation(X-m.x, m.y))) privateSym |= 2;
                }
                if (Vision.lastSeen[X-m.x][Y-m.y] > 0) {
                    if (!Vision.isMine(new MapLocation(X-m.x, Y-m.y))) privateSym |= 4;
                }
            } else if (map.isWall()) {
                if (Vision.lastSeen[m.x][Y-m.y] > 0) {
                    if (!Vision.isWall(new MapLocation(m.x, Y-m.y))) privateSym |= 1;
                }
                if (Vision.lastSeen[X-m.x][m.y] > 0) {
                    if (!Vision.isWall(new MapLocation(X-m.x, m.y))) privateSym |= 2;
                }
                if (Vision.lastSeen[X-m.x][Y-m.y] > 0) {
                    if (!Vision.isWall(new MapLocation(X-m.x, Y-m.y))) privateSym |= 4;
                }
            }
        }
        int knownSym = rc.readSharedArray(10);
        privateSym |= knownSym;
        if (rc.getLocation().isWithinDistanceSquared(kingPos[0], 16)) {
            if (privateSym != knownSym) {
                rc.squeak(privateSym);
                System.out.println("Updated sym");
            }
        } else if (privateSym != knownSym && rc.getRoundNum()%2 == 0) {
            rc.squeak(privateSym);
        }

        // Listen for other stuff
        for (Message message:rc.readSqueaks(-1)) {
            if (message.getBytes() < 8) {
                privateSym |= message.getBytes();
            }
        }
    }
}