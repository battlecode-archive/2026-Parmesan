package testbot.Utils;

import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.RobotController;

public class Vision {
    static int[][] lastSeen;

    public static void lookAround (RobotController rc) throws GameActionException {
        MapInfo[] mis = rc.senseNearbyMapInfos();
        for (MapInfo mi : mis) {
            lastSeen[mi.getMapLocation().x][mi.getMapLocation().y] = rc.getRoundNum();

        }
    }

    public static void init (RobotController rc) throws GameActionException {
        lastSeen = new int[rc.getMapWidth()][rc.getMapHeight()];
        for (int i = 0; i < rc.getMapWidth(); i++) for (int j = 0; j < rc.getMapHeight(); j++)
            lastSeen[i][j] = -3000;
    }
}
