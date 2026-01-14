package buttercontrol.Utils;

import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Direction;

class Threat {
    public static MapLocation loc;
    public static Direction dir;
    public static boolean threat;
    Threat(MapLocation m, Direction d, boolean t) {
        loc = m;
        dir = d;
        threat = t;
    }
}


class MapKnown {
    boolean isWall, isDirt, hasCheeseMine;
    MapKnown (MapInfo mi) {
        isWall = mi.isWall();
        isDirt = mi.isDirt();
        hasCheeseMine = mi.hasCheeseMine();
    }
    MapKnown() {
        isWall = isDirt = hasCheeseMine = false;
    }
}

class Thrown {
    public static MapLocation loc;
    public static Direction dir;
    Thrown (MapLocation m, Direction d) {
        loc = m;
        dir = d;
    }
    boolean isSafe (MapLocation check) {
        if (check.equals(loc)) return false;
        check = check.subtract(dir);
        if (check.equals(loc)) return false;
        check = check.subtract(dir);
        if (check.equals(loc)) return false;
        return true;
    }
}