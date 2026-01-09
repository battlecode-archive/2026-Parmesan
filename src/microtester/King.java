package microtester;

import battlecode.common.*;
import microtester.Utils.Globals;

public class King extends Globals {
    public static void run () throws GameActionException {
        if (rc.getRoundNum()>100) return;
        if(rc.canBuildRat(rc.getLocation().add(rc.getLocation().directionTo(new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2))).add(rc.getLocation().directionTo(new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2)))))
            rc.buildRat(rc.getLocation().add(rc.getLocation().directionTo(new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2))).add(rc.getLocation().directionTo(new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2))));
    }
}
