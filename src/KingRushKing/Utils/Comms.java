package KingRushKing.Utils;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.UnitType;


public class Comms extends Globals {

    public static void init () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            rc.writeSharedArray(63, 1);
        }
    }
    public static void startTurn () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            // Locations
            int x = (rc.readSharedArray(63)>>3*(rc.getRoundNum()%3))%8;
            rc.writeSharedArray(2*x, rc.getLocation().x);
            rc.writeSharedArray(2*x+1, rc.getLocation().y);

            int v = rc.readSharedArray(63);
            switch (rc.getRoundNum()%3) {
                case 0:
                    v += 1;
                    v &= 0b1111000111;
                    break;
                case 1:
                    v += 8;
                    v &= 0b1000111111;
                    break;
                case 2:
                    v += 64;
                    v &= 0b1111111000;
            }
            rc.writeSharedArray(63, v);
        } else {
            int n = getNumKings();
            for (int i = 0; i < n; i++) {
                kingPos[i] = new MapLocation(rc.readSharedArray(2*i), rc.readSharedArray(2*i+1));
            }
            for (int i = n; i < 5; i++) {
                kingPos[i] = null;
            }
        }
    }
    public static int getNumKings () throws GameActionException {
        return (rc.readSharedArray(63)>>3*((rc.getRoundNum()+2)%3))%8;
    }
    public static int getSymmetry () throws  GameActionException {
        return rc.readSharedArray(10);
    }
    public static void updateSymmetry (int x) throws GameActionException {
        rc.writeSharedArray(10, x);
    }
    public static void squeakNonsense () throws GameActionException {
        rc.squeak(2147483647);
    }
    public static MapLocation lowestID() throws GameActionException {
        int minID = 1000000;
        MapLocation ret = null;
        for (Message msg: rc.readSqueaks(rc.getRoundNum()-1)) {
            if (msg.getSenderID() <= minID && msg.getBytes() == 2147483647) {
                minID = msg.getSenderID();
                ret = msg.getSource();
            }
        }
        for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
            if (msg.getSenderID() <= minID && msg.getBytes() == 2147483647) {
                minID = msg.getSenderID();
                ret = msg.getSource();
            }
        }
        return ret;
    }
    public static void panic () throws GameActionException {
        rc.writeSharedArray(63, rc.readSharedArray(63)|512);
    }
    public static boolean doPanic () throws GameActionException {
        return (rc.readSharedArray(63)&512) != 0;
    }
    public static void stopPanic () throws GameActionException {
        rc.writeSharedArray(63, rc.readSharedArray(63)&0b0111111111);
    }
}
