package economybot.Roles;

import battlecode.common.*;
import economybot.Utils.*;

public class Miner extends Globals {

    static MapLocation cheese = null;
    static MapLocation mine = null;

    public static void run () throws GameActionException {
        if (cheese != null) {
            Navigator.moveTo(cheese, true);
            if (rc.canPickUpCheese(cheese)) {
                rc.pickUpCheese(cheese);
                Vision.pickUpCheese(cheese);
                if (rc.canTurn()) {
                    Vision.turn(rc.getLocation().directionTo(mine));
                }
            }
        }
        if (mine != null) {
            Movement.circle(mine);
            if (rc.canTurn()) {
                Direction dir = Vision.bestTurn();
                Vision.turn(dir);
            }
        }
        Movement.explore();
        Movement.indicateAllExplorePoints();
        Vision.lookAround();
        for (MapLocation ml: rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), rc.getType().visionConeRadiusSquared)) {
            if (Vision.isMine(ml)) {
                mine = ml;
                break;
            }
        }
    }

    public static void init () throws GameActionException {

    }
}