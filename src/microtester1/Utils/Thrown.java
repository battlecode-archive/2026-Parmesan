package microtester1.Utils;

import battlecode.common.Direction;
import battlecode.common.MapLocation;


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