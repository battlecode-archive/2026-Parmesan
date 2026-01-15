package microtester1.Utils;

import battlecode.common.Direction;
import battlecode.common.MapLocation;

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
