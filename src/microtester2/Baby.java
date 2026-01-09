package microtester2;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import microtester2.Utils.Attack;
import microtester2.Utils.Globals;
import microtester2.Utils.Navigator;

public class Baby extends Globals {

    static MapLocation spawn = null;
    public static MapLocation target = null;

    public static void run () throws GameActionException {
        Attack.attack(rc);




        target = new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2);
        Navigator.moveTo(target,true);
    }
}