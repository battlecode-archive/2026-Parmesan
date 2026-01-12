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
        if (bestID == rc.getID()) {
            if (closestKing != null && rc.getLocation().distanceSquaredTo(closestKing) <= 13)
                Navigator.moveTo(closestOnMap(rc.getLocation().add(closestKing.directionTo(rc.getLocation()))), true);
            else if (closestKing != null)
                Navigator.moveTo(closestKing, true);
        } else {
            Navigator.moveTo(bestLoc, true);
        }
        if (rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            Comms.init();
            Comms.startTurn();
            return true;
        }
        Comms.squeakGeneral();
        return false;
    }
    public static void run () throws GameActionException {
        Comms.setGeneralDirection(Direction.values()[rng.nextInt(9)]);
    }
}
