package throwmovetest.Utils;

import throwmovetest.Utils.Globals;
import throwmovetest.Utils.Navigator;
import throwmovetest.Utils.Vision;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

import java.util.ArrayList;

public class Movement extends Globals {

    static MapLocation targetLoc = null;
    static ArrayList<MapLocation> explorePoints = new ArrayList<>();
    static int turnsStuck = 0;
    static int bestDist;

    public static void indicateAllExplorePoints() throws GameActionException {
        for (MapLocation loc : explorePoints) {
            rc.setIndicatorDot(loc, 100, 255, 255);
        }
    }

    public static void moveTo (MapLocation target, boolean canDoSusStuff) throws GameActionException {
        Navigator.moveTo(target, canDoSusStuff);
        if (canDoSusStuff) ThrowMove.tryBeThrown();
    }

    public static void explore() throws GameActionException {
        // if theres no target, or reached target, or see target but unreachable
        if (targetLoc == null || rc.getLocation().equals(targetLoc) || turnsStuck > 14 || (throwmovetest.Utils.Vision.canSenseLocation(targetLoc) && !Vision.sensePassability(targetLoc))) {
            targetLoc = explorePoints.get(rng.nextInt(explorePoints.size()));
            turnsStuck = 0;
            bestDist = rc.getLocation().distanceSquaredTo(targetLoc);
        }

        throwmovetest.Utils.Movement.moveTo(targetLoc, true);

        int newDist = rc.getLocation().distanceSquaredTo(targetLoc);
        if (newDist < bestDist) {
            bestDist = newDist;
            turnsStuck = 0;
        } else turnsStuck++;
    }

    public static void init() {
        for (int i = mapWidth / 15; i < mapWidth / 2; i += (i + 6) / 2) {
            for (int j = mapHeight / 15; j < mapHeight / 2; j += (j + 6) / 2) {
                MapLocation locBL = new MapLocation(i, j);
                MapLocation locBR = new MapLocation(mapWidth - i - 1, j);
                MapLocation locTL = new MapLocation(i, mapHeight - j - 1);
                MapLocation locTR = new MapLocation(mapWidth - i - 1, mapHeight - j - 1);

                explorePoints.add(locBL);
                explorePoints.add(locBR);
                explorePoints.add(locTL);
                explorePoints.add(locTR);
            }
        }
    }

    public static void circle (MapLocation loc) throws GameActionException {
        if (!rc.isMovementReady()) return;
        MapLocation target = loc.add(rc.getLocation().directionTo(loc).rotateLeft());
        if (!rc.onTheMap(target)) target = loc;
        Movement.moveTo(target, false);
    }

}