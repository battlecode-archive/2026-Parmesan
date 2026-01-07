package economybot;

import battlecode.common.*;
import economybot.Utils.*;
import java.util.HashSet;

public class Bodyguard extends Globals {
    static MapLocation king = null;

    public static void run () throws GameActionException {
        // Search for king location
        king = kingLocation();
        if (rc.getLocation().distanceSquaredTo(king) > 12) Navigator.moveTo(king, true);
    }
}
