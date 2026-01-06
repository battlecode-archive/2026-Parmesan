package testbot.Utils;

import battlecode.common.*;

import java.awt.*;

class MapKnown {
    boolean isPassable, isWall, isDirt, hasCheeseMine;
    int cheeseAmount;
    TrapType trap;
    MapKnown (MapInfo mi) {
        isPassable = mi.isPassable();
        isWall = mi.isWall();
        isDirt = mi.isDirt();
        hasCheeseMine = mi.hasCheeseMine();
        cheeseAmount = mi.getCheeseAmount();
        trap = mi.getTrap();
    }
}

public class Vision {
    static int[][] lastSeen;
    static MapKnown[][] map;
    static Direction[] directions = {Direction.NORTH, Direction.NORTHEAST, Direction.EAST, Direction.SOUTHEAST, Direction.SOUTH, Direction.SOUTHWEST, Direction.WEST, Direction.NORTHWEST};

    public static void lookAround (RobotController rc) throws GameActionException {
        MapInfo[] mis = rc.senseNearbyMapInfos();
        for (MapInfo mi : mis) {
            lastSeen[mi.getMapLocation().x][mi.getMapLocation().y] = rc.getRoundNum();
            map[mi.getMapLocation().x][mi.getMapLocation().y] = new MapKnown(mi);
        }
    }

    public static Direction bestTurn (RobotController rc) throws GameActionException {
        return directions[0];
    }

    public static void placeTrap (MapLocation loc, TrapType trap) throws  GameActionException {
        map[loc.x][loc.y].trap = trap;
    }

    public static void digDirt (MapLocation loc) throws GameActionException {
        map[loc.x][loc.y].isDirt = false;
        map[loc.x][loc.y].isPassable = !map[loc.x][loc.y].isWall;
    }

    public static void placeDirt (MapLocation loc) throws GameActionException {
        map[loc.x][loc.y].isDirt = true;
        map[loc.x][loc.y].isPassable = false;
    }

    public static void init (RobotController rc) throws GameActionException {
        lastSeen = new int[rc.getMapWidth()][rc.getMapHeight()];
        for (int i = 0; i < rc.getMapWidth(); i++)
            for (int j = 0; j < rc.getMapHeight(); j++)
                lastSeen[i][j] = -3000;
    }
}
