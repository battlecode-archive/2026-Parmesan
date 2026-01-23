package squeakynewecon.Utils;
import squeakynewecon.Utils.*;
import battlecode.common.*;
import squeakynewecon.Utils.AdditionalClasses.MapKnown;
import squeakynewecon.Utils.AdditionalClasses.Thrown;

public class Vision extends Globals {
    public static int[][] lastSeen;
    public static MapKnown[][] map;
    public static boolean[][] isDangerous;
    public static RobotInfo[] enemies;
    public static MapLocation[] walls;
    public static int numWalls = 0;
    public static MapLocation[] mines;
    public static int numMines = 0;

    public static void lookAround () throws GameActionException {
        for (MapInfo mi : rc.senseNearbyMapInfos()) {
            int x = mi.getMapLocation().x, y = mi.getMapLocation().y;
            if (lastSeen[x][y] != rc.getRoundNum() && (map[x][y] == null || !map[x][y].isWall)) {
                lastSeen[x][y] = rc.getRoundNum();
                if (map[x][y] == null) {
                    map[x][y] = new MapKnown(mi);
//                    walls[numWalls++] = mi.getMapLocation();
//                    mines[numMines++] = mi.getMapLocation();
                } else {
                    map[x][y].isDirt = mi.isDirt();
                }
            }
        }
    }

    public static void turn (Direction dir) throws GameActionException {
        if (dir.equals(Direction.CENTER) || dir.equals(rc.getDirection()) || cantTurn || !rc.canTurn()) return;
        rc.turn(dir);
        lookAround();
    }

    static boolean turnLeft = false;

    public static Direction bestTurn () throws GameActionException {
        int sumX = rc.getLocation().x, sumY = rc.getLocation().y;
        for (int i = 0; i < newestSqueaks.length; i++) {
            sumX += newestSqueaks[i].getSource().x;
            sumY += newestSqueaks[i].getSource().y;
        }
        sumX = (sumX + (newestSqueaks.length + 1) / 2) / (newestSqueaks.length + 1);
        sumY = (sumY + (newestSqueaks.length + 1) / 2) / (newestSqueaks.length + 1);
        Direction d = rc.getLocation().directionTo(new MapLocation(sumX, sumY)).opposite();
        if (d.equals(Direction.CENTER)) {
            turnLeft = !turnLeft;
            if (turnLeft) return rc.getDirection().rotateLeft().rotateLeft();
            return rc.getDirection().rotateRight().rotateRight();
        }
        return d;
    }

    public static void turnJustBecause () throws GameActionException {
        if (rc.canTurn() && enemyRobots.length == 0 && newestSqueaks.length == 0) turn(bestTurn());
    }

    public static void senseNearbyEnemies() throws GameActionException {
        enemies = rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, opponentTeam);
    }

    public static boolean seenByEnemies() throws GameActionException{
        for (RobotInfo ri: enemies) {
            if (rc.getLocation().isWithinDistanceSquared(ri.location, ri.getType().visionConeRadiusSquared, ri.getDirection(), ri.getType().visionConeAngle)) {
                return true;
            }
        }
        return false;
    }

    public static void digDirt (MapLocation loc) throws GameActionException {
        if (map[loc.x][loc.y] == null)
            map[loc.x][loc.y] = new MapKnown();
        map[loc.x][loc.y].isDirt = false;
    }

    public static void placeDirt (MapLocation loc) throws GameActionException {
        if (map[loc.x][loc.y] == null)
            map[loc.x][loc.y] = new MapKnown();
        map[loc.x][loc.y].isDirt = true;
    }

    public static boolean hasSeenLocation(MapLocation loc) {
        return rc.onTheMap(loc) && map[loc.x][loc.y] != null;
    }

    public static boolean sensePassability (MapLocation loc) {
        return !map[loc.x][loc.y].isWall && !map[loc.x][loc.y].isDirt;
    }

    public static boolean isDirt (MapLocation loc) {
        return map[loc.x][loc.y] != null && map[loc.x][loc.y].isDirt;
    }

    public static boolean isWall (MapLocation loc) {
        return map[loc.x][loc.y].isWall;
    }

    public static boolean canReach (MapLocation loc) { return map[loc.x][loc.y].isReachable; }

    public static boolean isDangerous (MapLocation loc) {
        return false;
        //return isDangerous[loc.x][loc.y];
    }

    public static boolean isPassableWithDig (MapLocation loc) {
        return !map[loc.x][loc.y].isWall;
    }

    public static boolean isMine (MapLocation loc) { return map[loc.x][loc.y].hasCheeseMine;}

    public static void init () {
        lastSeen = new int[mapWidth][mapHeight];
        map = new MapKnown[mapWidth][mapHeight];
        isDangerous = new boolean[mapWidth][mapHeight];
        /*
        walls = new MapLocation[720];
        mines = new MapLocation[144];
         */
    }

    public static void startTurn () throws GameActionException {
        if (rc.getType() == UnitType.BABY_RAT)
            lookAround();
        // TODO: optimise by detecting canDig nearby or canMove nearby
        for (Thrown throwns: alliesThrown) {
            MapLocation loc = throwns.loc.add(throwns.dir);
            if (hasSeenLocation(loc)) {
                isDangerous[loc.x][loc.y] = true;
            }
            loc = loc.add(throwns.dir);
            if (hasSeenLocation(loc)) {
                isDangerous[loc.x][loc.y] = true;
            }
        }
    }

    public static void endTurn () throws GameActionException {
        for (Thrown throwns: alliesThrown) {
            MapLocation loc = throwns.loc.add(throwns.dir);
            if (hasSeenLocation(loc)) {
                isDangerous[loc.x][loc.y] = false;
            }
            loc = loc.add(throwns.dir);
            if (hasSeenLocation(loc)) {
                isDangerous[loc.x][loc.y] = false;
            }
        }
    }
}
