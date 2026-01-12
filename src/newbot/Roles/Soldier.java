package newbot.Roles;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.RobotInfo;
import newbot.Utils.Comms;
import newbot.Utils.Globals;
import newbot.Utils.Navigator;

public class Soldier extends Globals {
    public static void run() throws GameActionException {
        Direction dir = Comms.getGeneralDirection();
        Navigator.moveTo(closestOnMap(rc.getLocation().add(dir).add(dir).add(dir).add(rc.getLocation().directionTo(kingPos[1].add(dir).add(dir).add(dir).add(dir).add(dir)))),true);
        //TODO add some reporting code later
        //for(RobotInfo info: enemyRobots){
        //    rc.squeak(info.location.x * 100 + info.location.y);
        //}
    }
}
