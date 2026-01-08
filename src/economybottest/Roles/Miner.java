package economybottest.Roles;

import battlecode.common.*;
import economybottest.Utils.*;

public class Miner extends Globals {

    static MapLocation cheese = null;
    static MapLocation mine = null;

    public static void run () throws GameActionException {
        if (cheese != null) {
            boolean nocheese = false;
            if (Vision.getCheese(cheese) <= 0) {
                cheese = null;
                nocheese = true;
            }
            if (!nocheese) {
                Navigator.moveTo(cheese, true);
                if (rc.canPickUpCheese(cheese)) {
                    rc.pickUpCheese(cheese);
                    Vision.pickUpCheese(cheese);
                    cheese = null;
                    if (rc.canTurn()) {
                        if (mine == null) {
                            Vision.turn(Vision.bestTurn());
                            for (MapInfo mi : rc.senseNearbyMapInfos()) {
                                if (Vision.isMine(mi.getMapLocation())) {
                                    mine = mi.getMapLocation();
                                }
                            }
                        } else if (rc.getLocation().equals(mine)) {
                            Vision.turn(Vision.bestTurn());
                        } else
                            Vision.turn(rc.getLocation().directionTo(mine));
                    }
                }
            }
        }
        if (mine != null) {
            // try to place a trap at (+1, +1) and (-1, -1)
            if (rc.canPlaceRatTrap(mine.add(Direction.NORTHEAST))) rc.placeRatTrap(mine.add(Direction.NORTHEAST));
            if (rc.canPlaceRatTrap(mine.add(Direction.SOUTHWEST))) rc.placeRatTrap(mine.add(Direction.SOUTHWEST));
        }
        if (cheeseThreshold <= rc.getRawCheese() || rc.getRawCheese() > rc.getGlobalCheese()){
            Navigator.moveTo(closestKing(), true);
            if (rc.canTransferCheese(closestKing(), rc.getRawCheese()))
                rc.transferCheese(closestKing(), rc.getRawCheese());
            return;
        }
        if (mine != null) {
            Movement.circle(mine);
            if (rc.canTurn()) {
                Direction dir = Vision.bestTurn();
                Vision.turn(dir);
                for (MapInfo mi: rc.senseNearbyMapInfos()) {
                    if (Vision.getCheese(mi.getMapLocation()) > 0) {
                        cheese = mi.getMapLocation();
                        break;
                    }
                }
            }
            return;
        }
        Movement.explore();
        Movement.indicateAllExplorePoints();
        Vision.lookAround();

        for (MapInfo mi: rc.senseNearbyMapInfos()) {
            /*
            if (Vision.isMine(mi.getMapLocation())) {
                mine = mi.getMapLocation();
                break;
            }
            */
            if (cheese == null && Vision.getCheese(mi.getMapLocation()) > 0) {
                cheese = mi.getMapLocation();
                break;
            }
        }
    }

    public static void init () throws GameActionException {

    }
}