package rushbot.Utils;

import battlecode.common.*;
import java.util.*;

public class Movement extends Globals {

    static MapLocation targetLoc = null;
    static ArrayList<MapLocation> explorePoints = new ArrayList<>();

    public static void indicateAllExplorePoints(RobotController rc) throws GameActionException {
        for (MapLocation loc : explorePoints) {
            rc.setIndicatorDot(loc, 100, 255, 255);
        }
    }

    public static void explore(RobotController rc) throws GameActionException {
        // if theres no target, or reached target, or see target but unreachable
        if (targetLoc == null || rc.getLocation() == targetLoc || (Vision.canSenseLocation(targetLoc) && !Vision.sensePassability(targetLoc))) {
            targetLoc = explorePoints.get(rng.nextInt(explorePoints.size()));
        }

        Navigator.moveTo(targetLoc, true);
    }

    public static void init(RobotController rc) {
        for (int i = 1; i + exploreEdgeWidth < mapWidth / 2; i += i) {
            for (int j = 1; j + exploreEdgeWidth < mapHeight / 2; j += j) {
                MapLocation locBL = new MapLocation(i + exploreEdgeWidth, j + exploreEdgeWidth);
                MapLocation locBR = new MapLocation(mapWidth - i - exploreEdgeWidth, j + exploreEdgeWidth);
                MapLocation locTL = new MapLocation(i + exploreEdgeWidth, mapHeight - j - exploreEdgeWidth);
                MapLocation locTR = new MapLocation(mapWidth - i - exploreEdgeWidth, mapHeight - j - exploreEdgeWidth);

                explorePoints.add(locBL);
                explorePoints.add(locBR);
                explorePoints.add(locTL);
                explorePoints.add(locTR);
            }
        }
    }

}