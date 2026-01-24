package sigmaballs.Roles;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import sigmaballs.Baby;
import sigmaballs.King;
import sigmaballs.Utils.Comms;
import sigmaballs.Utils.Globals;
import sigmaballs.Utils.Navigator;

public class Multiking extends Globals {
    public static MapLocation newKingPos = null;
    public static int roundsCircled = 0;
    public static boolean isMultiking () throws GameActionException {
        newKingPos = Comms.needNewKing();
        return Comms.getNumberBots() <= botsForNewKing && newKingPos != null;
    }
    public static void run () throws GameActionException {
        for (MapLocation ml: kingPos) {
            if (ml == null) break;
            if (ml.distanceSquaredTo(newKingPos) <= closeToKing) {
                Baby.isNewKing = false;
                return;
            }
        }
        rc.setIndicatorString(newKingPos.toString());
        Navigator.moveTo(newKingPos, true);
        if (rc.getLocation().distanceSquaredTo(newKingPos) <= 8) {
            roundsCircled++;
            Comms.squeakForSacrifices(newKingPos);
        }
        if (rc.getLocation().distanceSquaredTo(newKingPos) <= 8 && rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            King.run();
            return;
        }
        if (roundsCircled >= giveUpNewKing) {
            Baby.isNewKing = false;
        }
    }
}
