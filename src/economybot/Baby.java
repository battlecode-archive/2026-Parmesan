package economybot;

import battlecode.common.*;
import economybot.Utils.*;
import economybot.Roles.*;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static Boolean explorer = false;

    public static void run () throws GameActionException {

        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();

            if (rc.getID() % 4 == 0) {
                explorer = true;
            }
        }

        if (Miner.shouldBeMiner()) {
            Miner.run();
        } else if (explorer) {
            Movement.explore();
        } else {
            Rush.run(spawn);
        }
    }
}