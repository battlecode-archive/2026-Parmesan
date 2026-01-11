package buttercontrol;

import battlecode.common.*;
import buttercontrol.Roles.AntiCat;
import buttercontrol.Roles.Miner;
import buttercontrol.Roles.Rush;
import buttercontrol.Utils.*;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static boolean explorer = false;
    public static int privateSym = 0;
    static int lastKnownHP = -1;
    static int noCombat = 0;

    public static void run () throws GameActionException {
        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();
            lastKnownHP = rc.getHealth();

            if (rc.getID() % 2 == 0) {
                explorer = true;
            }
        }
        // update last known damage
        if (rc.getHealth() < lastKnownHP) {
            lastKnownHP = rc.getHealth();
            noCombat = 0;
        } else {
            noCombat ++;
        }
        MapLocation catLoc = null;
        for (RobotInfo ri : rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, Team.NEUTRAL)) {
            if (rc.getLocation().isWithinDistanceSquared(ri.location, ri.getType().visionConeRadiusSquared, ri.getDirection(), ri.getType().visionConeAngle)) {
                catLoc = ri.location;
                break;
            }
        }

        // check for emergency mode
        if (rc.readSharedArray(60) > 0 && rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            return;
        }

        if (noCombat > pacifistRounds) {
            explorer = true;
        }

        Attack.attack(rc);
        if (catLoc != null && AntiCat.run(catLoc)) {
            // lmao do nothing here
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
                hasSqueaked = true;
                System.out.println("Updated sym");
            }
        } else if (privateSym != knownSym && rc.getRoundNum()%2 == 0) {
            rc.squeak(privateSym);
            hasSqueaked = true;
        }

        // Listen for other stuff
        for (Message message:rc.readSqueaks(-1)) {
            if (message.getBytes() < 8) {
                System.out.println(message.getBytes());
                privateSym |= message.getBytes();
            }
        }

        // Squeak to draw cat attention
        if (!hasSqueaked && !Miner.returningToKing) Comms.squeakNonsense();
    }
}