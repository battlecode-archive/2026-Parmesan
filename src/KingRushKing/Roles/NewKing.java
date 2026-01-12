package KingRushKing.Roles;

import KingRushKing.Utils.Comms;
import KingRushKing.Utils.Globals;
import KingRushKing.Utils.Navigator;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class NewKing extends Globals {
    static MapLocation best = null;
    public static boolean shouldMakeKing () throws GameActionException {
        if (Rush.kingFound) return false;
        if (Comms.doPanic()) {
            Comms.squeakNonsense();
            best = Comms.lowestID();
            return best != null;
        }
        return false;
    }
    public static void run () throws GameActionException {
        rc.setIndicatorString("PANICC!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        Navigator.moveTo(best, true);
        if (rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            Comms.stopPanic();
        }
    }
}
