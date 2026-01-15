package buttercontrol.Utils;

import battlecode.common.MapLocation;
import battlecode.common.Direction;


class Thrown {
    MapLocation loc;
    Direction dir;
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