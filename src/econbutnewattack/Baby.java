package econbutnewattack;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import econbutnewattack.Roles.Miner;
import econbutnewattack.Roles.Rush;
import econbutnewattack.Utils.Globals;
import econbutnewattack.Utils.Movement;
import econbutnewattack.Utils.Attack;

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
        Attack.attack(rc);

        if (Miner.shouldBeMiner()) {
            Miner.run();
        } else if (explorer) {
            Movement.explore();
        } else {
            Rush.run(spawn);
        }
    }
}