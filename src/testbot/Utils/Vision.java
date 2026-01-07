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
    MapKnown() {
        isPassable = isWall = isDirt = hasCheeseMine = false;
        cheeseAmount = 0;
        trap = TrapType.NONE;
    }
}

public class Vision extends Globals {
    static int[][] lastSeen;
    static MapKnown[][] map;

    public static void lookAround () throws GameActionException {
        MapInfo[] mis = Helper.surroundings;
        for (MapInfo mi : mis) {
            lastSeen[mi.getMapLocation().x][mi.getMapLocation().y] = Helper.roundNum;
            map[mi.getMapLocation().x][mi.getMapLocation().y] = new MapKnown(mi);
        }
    }

    public static Direction bestTurn () throws GameActionException {
        int[] score = {0, 0, 0, 0, 0, 0, 0, 0};
        // to save bytecode checking only 4 directions might be better

        int x = rc.getLocation().x, y = rc.getLocation().y;
        for (int i = -1; i*i <= rc.getType().visionConeRadiusSquared; i--) {
            for (int j = -1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j--) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > i) {
                    if (map[x+i][y+j] == null) {
                        score[5] += 3000;
                        score[6] += 3000;
                    } else {
                        score[5] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[6] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else if (j < i) {
                    if (map[x+i][y+j] == null) {
                        score[4] += 3000;
                        score[5] += 3000;
                    } else {
                        score[4] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[5] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else {
                    if (map[x+i][y+j] == null) {
                        score[4] += 3000;
                        score[5] += 3000;
                        score[6] += 3000;
                    } else {
                        score[4] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[5] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[6] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                }
            }
            if (0 <= x+i) {
                if (map[x + i][y] == null) {
                    score[5] += 3000;
                    score[6] += 3000;
                    score[7] += 3000;
                } else {
                    score[5] += Helper.roundNum - lastSeen[x + i][y];
                    score[6] += Helper.roundNum - lastSeen[x + i][y];
                    score[7] += Helper.roundNum - lastSeen[x + i][y];
                }
            }
            for (int j = 1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j++) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > -i) {
                    if (map[x+i][y+j] == null) {
                        score[7] += 3000;
                        score[0] += 3000;
                    } else {
                        score[7] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[0] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else if (j < -i) {
                    if (map[x+i][y+j] == null) {
                        score[6] += 3000;
                        score[7] += 3000;
                    } else {
                        score[6] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[7] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else {
                    if (map[x+i][y+j] == null) {
                        score[6] += 3000;
                        score[7] += 3000;
                        score[0] += 3000;
                    } else {
                        score[6] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[7] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[0] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                }
            }
        }

        for (int j = 1; j*j <= rc.getType().visionConeRadiusSquared; j++) {
            if (!rc.onTheMap(new MapLocation(x, y+j))) break;
            if (map[x][y+j] == null) {
                score[7] += 3000;
                score[0] += 3000;
                score[1] += 3000;
            } else {
                score[7] += Helper.roundNum-lastSeen[x][y+j];
                score[0] += Helper.roundNum-lastSeen[x][y+j];
                score[1] += Helper.roundNum-lastSeen[x][y+j];
            }
        }
        for (int j = -1; j*j <= rc.getType().visionConeRadiusSquared; j--) {
            if (!rc.onTheMap(new MapLocation(x, y+j))) break;
            if (map[x][y+j] == null) {
                score[3] += 3000;
                score[4] += 3000;
                score[5] += 3000;
            } else {
                score[3] += Helper.roundNum-lastSeen[x][y+j];
                score[4] += Helper.roundNum-lastSeen[x][y+j];
                score[5] += Helper.roundNum-lastSeen[x][y+j];
            }
        }




        for (int i = 1; i*i <= rc.getType().visionConeRadiusSquared; i++) {
            for (int j = -1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j--) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (-j > i) {
                    if (map[x+i][y+j] == null) {
                        score[3] += 3000;
                        score[4] += 3000;
                    } else {
                        score[3] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[4] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else if (-j < i) {
                    if (map[x+i][y+j] == null) {
                        score[2] += 3000;
                        score[3] += 3000;
                    } else {
                        score[2] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[3] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else {
                    if (map[x+i][y+j] == null) {
                        score[2] += 3000;
                        score[3] += 3000;
                        score[4] += 3000;
                    } else {
                        score[2] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[3] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[4] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                }
            }
            if (x+i < Helper.width) {
                if (map[x + i][y] == null) {
                    score[5] += 3000;
                    score[6] += 3000;
                    score[7] += 3000;
                } else {
                    score[5] += Helper.roundNum - lastSeen[x + i][y];
                    score[6] += Helper.roundNum - lastSeen[x + i][y];
                    score[7] += Helper.roundNum - lastSeen[x + i][y];
                }
            }
            for (int j = 1; j*j+i*i <= rc.getType().visionConeRadiusSquared; j++) {
                if (!rc.onTheMap(new MapLocation(x+i, y+j))) break;
                if (j > i) {
                    if (map[x+i][y+j] == null) {
                        score[0] += 3000;
                        score[1] += 3000;
                    } else {
                        score[0] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[1] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else if (j < -i) {
                    if (map[x+i][y+j] == null) {
                        score[1] += 3000;
                        score[2] += 3000;
                    } else {
                        score[1] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[2] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                } else {
                    if (map[x+i][y+j] == null) {
                        score[0] += 3000;
                        score[1] += 3000;
                        score[2] += 3000;
                    } else {
                        score[0] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[1] += Helper.roundNum-lastSeen[x+i][y+j];
                        score[2] += Helper.roundNum-lastSeen[x+i][y+j];
                    }
                }
            }
        }
        int best = 0;
        for (int i = 1; i < 8; i++) if (score[i] > score[best]) best = i;
        return Helper.directions[best];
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

    public static boolean canSenseLocation (MapLocation loc) {
        return rc.onTheMap(loc) && map[loc.x][loc.y] != null;
    }

    public static boolean sensePassability (MapLocation loc) {
        return map[loc.x][loc.y].isPassable;
    }

    public static boolean isDirt (MapLocation loc) {
        return map[loc.x][loc.y] != null && map[loc.x][loc.y].isDirt;
    }


    public static void init () {
        lastSeen = new int[Helper.width][Helper.height];
        map = new MapKnown[Helper.width][Helper.height];
    }

    public static void startTurn () throws GameActionException {
        lookAround();
        // TODO: optimise by detecting canDig nearby or canMove nearby
    }
}
