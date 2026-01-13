package newbot.Roles;

import battlecode.common.*;
import newbot.Utils.Movement;
import newbot.Utils.Comms;
import newbot.Utils.Globals;
import newbot.Utils.Navigator;

public class Soldier extends Globals {
    public static void run() throws GameActionException {
        Direction dir = Comms.getGeneralDirection();
        rc.setIndicatorDot(kingPos[1], 0, 255, 0);
        MapLocation loc = closestOnMap(kingPos[1].add(dir).add(dir).add(dir).add(dir).add(dir));
        if (rc.getLocation().distanceSquaredTo(loc) > 20)
            Navigator.moveTo(loc,true);
        else {
            Miner.run();
        }
        if (!hasSqueaked && rc.senseNearbyRobots(-1, opponentTeam).length > 0)
            Comms.squeakFighting();
        //TODO add some reporting code later
        //for(RobotInfo info: enemyRobots){
        //    rc.squeak(info.location.x * 100 + info.location.y);
        //}
        for (MapLocation ml: rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), 2)) {
            if (rc.canPickUpCheese(ml)) {
                rc.pickUpCheese(ml);
                break;
            }
        }
    }
}
