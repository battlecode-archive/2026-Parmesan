package testbot.Utils;

import battlecode.common.GameActionException;
import battlecode.common.RobotController;
import battlecode.common.UnitType;

public class Comms extends Globals {

    public static void init () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            rc.writeSharedArray(0, 64);
        }
    }
    public static void startTurn () throws GameActionException {
        if (rc.getType().equals(UnitType.RAT_KING)) {
            int v = rc.readSharedArray(0);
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
        }
    }
    public static int getNumKings () throws GameActionException {
        return (rc.readSharedArray(0)>>3*((rc.getRoundNum()+2)%3))%8;
    }
}
