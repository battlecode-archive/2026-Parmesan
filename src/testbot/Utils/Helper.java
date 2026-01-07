package testbot.Utils;

import battlecode.common.*;
import java.util.Random;

public class Helper {
    // Real Constants
    public static final int cheeseCap = 40;
    public static final int maxSquares = 80;
    public static final int trapGlobalCheeseThreshold = 250;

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

    public static void init(RobotController rc) {
        rng = new Random(rc.getID());
        width = rc.getMapWidth();
        height = rc.getMapHeight();
    }

    public static void startTurn(RobotController rc) {
        roundNum++;
        surroundings = rc.senseNearbyMapInfos();
        nearbyRobots = rc.senseNearbyRobots();
    }

    public static MapLocation[] getRobotLocations(MapLocation loc, UnitType type) {
        if (type == UnitType.RAT_KING) {
            return new MapLocation[] {
                    loc.add(directions[0]),
                    loc.add(directions[1]),
                    loc.add(directions[2]),
                    loc.add(directions[3]),
                    loc.add(directions[4]),
                    loc.add(directions[5]),
                    loc.add(directions[6]),
                    loc.add(directions[7]),
                    loc.add(directions[8])
            };
        }
        if (type == UnitType.CAT) {
            return new MapLocation[] {
                    loc.add(Direction.NORTH),
                    loc.add(Direction.NORTHEAST),
                    loc.add(Direction.EAST),
                    loc.add(Direction.NORTH),
                    loc.add(Direction.CENTER)
            };
        }
        return new MapLocation[] {loc};
    }
}
