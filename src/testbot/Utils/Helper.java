package testbot.Utils;

import battlecode.common.*;

import java.util.Random;

public class Helper {
    // Real Constants
    public static final int cheeseCap = 40;
    public static final int maxSquares = 80;

    // Helper functions
    public static Random rng;
    public static int width, height;
    public static int roundNum;
    public static final Direction[] directions = {
            Direction.NORTH,
            Direction.NORTHEAST,
            Direction.EAST,
            Direction.SOUTHEAST,
            Direction.SOUTH,
            Direction.SOUTHWEST,
            Direction.WEST,
            Direction.NORTHWEST,
            Direction.CENTER
    };
    public static MapInfo[] surroundings = null;
    public static RobotInfo[] nearbyRobots = null;
    public static void init (RobotController rc) {
        rng = new Random(rc.getID());
        width = rc.getMapWidth();
        height = rc.getMapHeight();
    }
    public static void startTurn (RobotController rc) {
        roundNum++;
        surroundings = rc.senseNearbyMapInfos();
        nearbyRobots = rc.senseNearbyRobots();
    }
}
