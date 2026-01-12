package newbot.Roles;

import newbot.Utils.*;
import battlecode.common.*;

public class General extends Globals {
    public static boolean makeGeneral () throws GameActionException {
        MapLocation bestLoc = null;
        int bestID = rc.getID();
        for (Message msg: rc.readSqueaks(rc.getRoundNum()-1)) {
            if (msg.getBytes() == -1) {
                if (msg.getSenderID() <= bestID) {
                    bestID = msg.getSenderID();
                    bestLoc = msg.getSource();
                }
            }
        }
        for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
            if (msg.getBytes() == -1) {
                if (msg.getSenderID() <= bestID) {
                    bestID = msg.getSenderID();
                    bestLoc = msg.getSource();
                }
            }
        }
        if (bestID != rc.getID() && rc.getLocation().distanceSquaredTo(closestKing) <= 8) {
            Navigator.moveTo(rc.getLocation().add(closestKing.directionTo(rc.getLocation())), true);
        }
        if (rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            Comms.init();
            return true;
        }
        Comms.squeakGeneral();
        return false;
    }
    public static void run () throws GameActionException {
        Comms.setGeneralDirection();
    }
}
