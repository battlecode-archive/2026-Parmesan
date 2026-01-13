package buttercontrol.Utils;

import battlecode.common.*;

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
    MapKnown() {
        isPassable = isWall = isDirt = hasCheeseMine = false;
        cheeseAmount = 0;
        trap = TrapType.NONE;
    }
}

public class Vision extends Globals {
    public static int[][] lastSeen;
    static MapKnown[][] map;
    public static RobotInfo[] enemies;
    public static MapLocation[] walls;
    public static int numWalls = 0;
    public static MapLocation[] mines;
    public static int numMines = 0;

    public static void lookAround () throws GameActionException {
        for (MapInfo mi : rc.senseNearbyMapInfos()) {
            int x = mi.getMapLocation().x, y = mi.getMapLocation().y;
            if (lastSeen[x][y] != rc.getRoundNum()&& (map[x][y] == null || !map[x][y].isWall)) {
                lastSeen[x][y] = rc.getRoundNum();
                if (map[x][y] == null) {
                    map[x][y] = new MapKnown(mi);
//                    walls[numWalls++] = mi.getMapLocation();
//                    mines[numMines++] = mi.getMapLocation();
                } else {
                    map[x][y].isDirt = mi.isDirt();
                    map[x][y].isWall = mi.isWall();
                    map[x][y].isPassable = !map[x][y].isDirt && !map[x][y].isWall;
                    map[x][y].trap = mi.getTrap();
                    map[x][y].cheeseAmount = mi.getCheeseAmount();
                    map[x][y].hasCheeseMine = mi.hasCheeseMine();
                }
            }
        }
    }

    public static void turn (Direction dir) throws GameActionException {
        if (dir.equals(Direction.CENTER) || dir.equals(rc.getDirection()) || cantTurn) return;
        Vision.turn(dir);
        lookAround();
    }

    static boolean turnLeft = false;

    public static Direction bestTurn () throws GameActionException {
        if (true) {
            turnLeft = !turnLeft;
            if (turnLeft) return rc.getDirection().rotateLeft().rotateLeft();
            return rc.getDirection().rotateRight().rotateRight();
        }
        //System.out.println(Clock.getBytecodeNum());
        int[] score = {0, 0, 0, 0, 0, 0, 0, 0};
        // to save bytecode checking only 4 directions might be better

        int x = rc.getLocation().x, y = rc.getLocation().y;
        for (int i = -1; i*i <= rc.getType().visionConeRadiusSquared; i--) {
            for (int j = -1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j--) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > i) {
                    score[5] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[6] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                } else if (j < i) {
                    // score[4] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[5] += rc.getRoundNum()-lastSeen[x+i][y+j];
                } else {
                    // score[4] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[5] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[6] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                }
            }
            if (0 <= x+i) {
                score[5] += rc.getRoundNum()- lastSeen[x + i][y];
                // score[6] +=  rc.getRoundNum()- lastSeen[x + i][y];
                score[7] += rc.getRoundNum()- lastSeen[x + i][y];
            }
            for (int j = 1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j++) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > -i) {
                    score[7] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[0] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                } else if (j < -i) {
                    // score[6] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[7] += rc.getRoundNum()-lastSeen[x+i][y+j];
                } else {
                    // score[6] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[7] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[0] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                }
            }
        }

        for (int j = 1; j*j <= rc.getType().visionConeRadiusSquared; j++) {
            if (!rc.onTheMap(new MapLocation(x, y+j))) break;
            score[7] += rc.getRoundNum()-lastSeen[x][y+j];
            // score[0] +=  rc.getRoundNum()-lastSeen[x][y+j];
            score[1] += rc.getRoundNum()-lastSeen[x][y+j];
        }
        for (int j = -1; j*j <= rc.getType().visionConeRadiusSquared; j--) {
            if (!rc.onTheMap(new MapLocation(x, y+j))) break;
            score[3] += rc.getRoundNum()-lastSeen[x][y+j];
            // score[4] +=  rc.getRoundNum()-lastSeen[x][y+j];
            score[5] += rc.getRoundNum()-lastSeen[x][y+j];
        }

        for (int i = 1; i*i <= rc.getType().visionConeRadiusSquared; i++) {
            for (int j = -1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j--) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (-j > i) {
                    score[3] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[4] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                } else if (-j < i) {
                    // score[2] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[3] += rc.getRoundNum()-lastSeen[x+i][y+j];
                } else {
                    // score[2] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[3] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[4] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                }
            }
            if (x+i < mapWidth) {
                score[5] += rc.getRoundNum()- lastSeen[x + i][y];
                // score[6] +=  rc.getRoundNum()- lastSeen[x + i][y];
                score[7] += rc.getRoundNum()- lastSeen[x + i][y];
            }
            for (int j = 1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j++) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > i) {
                    // score[0] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[1] += rc.getRoundNum()-lastSeen[x+i][y+j];
                } else if (j < -i) {
                    score[1] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[2] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                } else {
                    // score[0] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                    score[1] += rc.getRoundNum()-lastSeen[x+i][y+j];
                    // score[2] +=  rc.getRoundNum()-lastSeen[x+i][y+j];
                }
            }
        }
        int best = 0;
        for (int i = 1; i < 8; i++) if (score[i] > score[best]) best = i;
        //System.out.println(Clock.getBytecodeNum());
        return directions[best];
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

    public static void placeTrap (MapLocation loc, TrapType trap) throws  GameActionException {
        map[loc.x][loc.y].trap = trap;
    }

    public static void digDirt (MapLocation loc) throws GameActionException {
        if (map[loc.x][loc.y] == null)
            map[loc.x][loc.y] = new MapKnown();
        map[loc.x][loc.y].isDirt = false;
        map[loc.x][loc.y].isPassable = !map[loc.x][loc.y].isWall;
    }

    public static void placeDirt (MapLocation loc) throws GameActionException {
        if (map[loc.x][loc.y] == null)
            map[loc.x][loc.y] = new MapKnown();
        map[loc.x][loc.y].isDirt = true;
        map[loc.x][loc.y].isPassable = false;
    }

    public static void pickUpCheese (MapLocation loc) {
        if (map[loc.x][loc.y] == null)
            map[loc.x][loc.y] = new MapKnown();
        map[loc.x][loc.y].cheeseAmount = 0;

    }

    public static boolean hasSeenLocation(MapLocation loc) {
        return rc.onTheMap(loc) && map[loc.x][loc.y] != null;
    }

    public static boolean sensePassability (MapLocation loc) {
        return map[loc.x][loc.y].isPassable;
    }

    public static boolean isDirt (MapLocation loc) {
        return map[loc.x][loc.y] != null && map[loc.x][loc.y].isDirt;
    }

    public static boolean isWall (MapLocation loc) {
        return map[loc.x][loc.y].isWall;
    }

    public static boolean isPassableWithDig (MapLocation loc) {
        return !map[loc.x][loc.y].isWall;
    }

    public static boolean isMine (MapLocation loc) { return map[loc.x][loc.y].hasCheeseMine;}

    public static int getCheese (MapLocation loc) {
        return map[loc.x][loc.y].cheeseAmount;
    }

    public static void init () {
        lastSeen = new int[mapWidth][mapHeight];
        map = new MapKnown[mapWidth][mapHeight];
        walls = new MapLocation[720];
        mines = new MapLocation[144];
    }

    public static void startTurn () throws GameActionException {
        if (rc.getType() == UnitType.BABY_RAT)
            lookAround();
        // TODO: optimise by detecting canDig nearby or canMove nearby
    }
}
