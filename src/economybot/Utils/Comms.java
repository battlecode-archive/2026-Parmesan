package economybot.Utils;

import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import battlecode.common.MapLocation;



public class Comms extends Globals {

    public static void init () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            rc.writeSharedArray(63, 64);
        }
    }
    public static void startTurn () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            // Locations
            int x = getNumKings();
            rc.writeSharedArray(2*x, rc.getLocation().x);
            rc.writeSharedArray(2*x+1, rc.getLocation().y);

            int v = rc.readSharedArray(63);
            switch (roundNum%3) {
                case 0:
                    v += 1;
                    v &= 455; // (1<<9)-1-(8+16+32)
                    break;
                case 1:
                    v += 8;
                    v &= 63; // (1<<6)-1
                    break;
                case 2:
                    v += 64;
                    v &= 504; // (1<<9)-1-(1+2+4)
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
}
