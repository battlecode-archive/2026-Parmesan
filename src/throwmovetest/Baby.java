package throwmovetest;

import battlecode.common.*;
import throwmovetest.Roles.AntiCat;
import throwmovetest.Roles.Miner;
import throwmovetest.Roles.Rush;
import throwmovetest.Utils.*;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static boolean explorer = false;
    public static int privateSym = 0;

    public static void run () throws GameActionException {
        if (Miner.shouldBeMiner()) {
            Miner.run();
        } else {
            Movement.explore();
            rc.setIndicatorString("explore");
        }
        ThrowMove.run();
    }
}