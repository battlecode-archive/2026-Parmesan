package rushbot;

import battlecode.common.*;
import rushbot.Utils.*;
import java.util.HashSet;

public class Bodyguard extends Globals {
    static MapLocation king = null;
    static MapLocation lastFound = null;
    static MapLocation catLoc = null;

    public static void run () throws GameActionException {
        // Search for king location
        king = null;
        HashSet<MapLocation> enemyLocs = new HashSet<MapLocation>();
        for (RobotInfo robot : nearbyRobots) {
            if (robot.getTeam() == rc.getTeam() && robot.getType() == UnitType.RAT_KING) {
                king = robot.getLocation();
                rc.setIndicatorDot(rc.getLocation(), 255, 0, 0);
                rc.setIndicatorDot(king, 0, 255, 0);
            }
            if (robot.getTeam() != rc.getTeam()) enemyLocs.add(robot.getLocation());
            if (robot.getType() == UnitType.CAT) catLoc = robot.getLocation();
        }
        if (rc.canTurn()) {
            rc.turn(directions[rng.nextInt(8)]);
            Vision.lookAround();
        }
        for (RobotInfo robot : nearbyRobots) {
            if (robot.getTeam() == rc.getTeam() && robot.getType() == UnitType.RAT_KING) {
                king = robot.getLocation();
                rc.setIndicatorDot(rc.getLocation(), 255, 0, 0);
                rc.setIndicatorDot(king, 0, 255, 0);
            }
            if (robot.getTeam() != rc.getTeam()) enemyLocs.add(robot.getLocation());
            if (robot.getType() == UnitType.CAT) catLoc = robot.getLocation();
        }
        if (king == null) king = lastFound;
        if (king != null) Navigator.moveTo(king, true);
        lastFound = king;

        // Do something if it sees a cat
        if (catLoc != null) {
            MapLocation best = null;
            int distance = 1000000;
            for (Direction dir:directions) {
                MapLocation candidate = rc.getLocation().add(dir);
                if (rc.canPlaceCatTrap(candidate)) {
                    int currDist = candidate.distanceSquaredTo(catLoc);
                    if (currDist < distance) {
                        distance = currDist;
                        best = candidate;
                    }
                }
            }
            if (best != null && rc.canPlaceCatTrap(best)) rc.placeCatTrap(best);
        }
        // Try to build traps against invading rats
        MapLocation best = null;
        int sumDistance = 100000000;
        int enemies = 0;
        for (RobotInfo robot:nearbyRobots) if (robot.getTeam() != rc.getTeam()) enemies ++;
        for (Direction dir:directions) {
            MapLocation candidate = rc.getLocation().add(dir);
            if (rc.canPlaceRatTrap(candidate)) {
                int distance = 0;
                for (MapLocation maploc:enemyLocs) {
                    distance += candidate.distanceSquaredTo(maploc);
                }
                if (distance < sumDistance) {
                    sumDistance = distance;
                    best = candidate;
                }
            }
        }
        if (enemies >= trapThreshold && best != null && rc.canPlaceRatTrap(best)) {
            rc.placeRatTrap(best);
        }
    }
}
