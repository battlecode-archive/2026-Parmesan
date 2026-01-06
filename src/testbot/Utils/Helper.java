package testbot.Utils;

import battlecode.common.*;

import java.util.Random;

public class Helper {
    public static Random rng;
    public static int width, height;
    public static int roundNum;
    static final Direction[] directions = {
            Direction.NORTH,
            Direction.NORTHEAST,
            Direction.EAST,
            Direction.SOUTHEAST,
            Direction.SOUTH,
            Direction.SOUTHWEST,
            Direction.WEST,
            Direction.NORTHWEST,
    };
    static final int cheeseCap = 30;
    public static MapInfo[] surroundings = null;
    public static void init (RobotController rc) {
        rng = new Random(rc.getID());
        width = rc.getMapWidth();
        height = rc.getMapHeight();
        surroundings = rc.senseNearbyMapInfos();
    }
    public static void startTurn () {
        roundNum++;
    }
}
