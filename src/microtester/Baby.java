package microtester;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;
import microtester.Utils.Attack;
import microtester.Utils.Globals;
import microtester.Utils.Navigator;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static MapLocation target = null;

    public static void run () throws GameActionException {

        for (RobotInfo robot: rc.senseNearbyRobots(-1,rc.getTeam().opponent()))
            Attack.attack(rc,robot);




        target = new MapLocation(rc.getMapWidth()/2,rc.getMapHeight()/2);
        Navigator.moveTo(target,true);
    }
}