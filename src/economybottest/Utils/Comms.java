package economybottest.Utils;

import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import battlecode.common.MapLocation;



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
            switch (roundNum%3) {
                case 0:
                    v += 1;
                    v &= 0b111000111;
                    break;
                case 1:
                    v += 8;
                    v &= 0b111111;
                    break;
                case 2:
                    v += 64;
                    v &= 0b111111000;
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
    public static void setBodyguard(int id) throws GameActionException {
        int a = (id >> 10);
        int b = id - (a << 10);
        rc.writeSharedArray(10, a);
        rc.writeSharedArray(11, b);
    }
    public static int getBodyguard() throws GameActionException {
        return (rc.readSharedArray(10) << 10) + rc.readSharedArray(11);
    }
}
