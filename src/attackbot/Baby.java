package attackbot;

import attackbot.Roles.NewKing;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;
import battlecode.common.Team;
import attackbot.Roles.Miner;
import attackbot.Roles.Rush;
import attackbot.Utils.Comms;
import attackbot.Utils.Globals;
import attackbot.Utils.Movement;
import attackbot.Utils.Attack;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static boolean explorer = false;
    static int catSeen = 0;

    public static void run () throws GameActionException {

        for (RobotInfo ri : rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, Team.NEUTRAL)) {
            if (rc.getLocation().isWithinDistanceSquared(ri.location, ri.getType().visionConeRadiusSquared, ri.getDirection(), ri.getType().visionConeAngle)) {
                catSeen = 12;
                break;
            }
        }
        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();

            if (rc.getID() % 4 == 0) {
                explorer = true;
            }
        }

        if (NewKing.shouldMakeKing()) {
            NewKing.run();
            Attack.attack();
            return;
        }

        Attack.attack();
        if (catSeen > 0) {
            Rush.run(spawn);
            catSeen--;
        } else if (Miner.shouldBeMiner()) {
            Miner.run();
        } else if (explorer) {
            Movement.explore();
        } else {
            Rush.run(spawn);
        }
    }
}