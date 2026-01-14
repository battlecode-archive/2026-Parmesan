package buttercontrol.Utils;

import battlecode.common.MapLocation;
import battlecode.common.Direction;

public class Threat {
    public static MapLocation loc = null;
    public static Direction dir = null;
    public static boolean threat = false;
    Threat(MapLocation m, Direction d, boolean t) {
        loc = m;
        dir = d;
        threat = t;
    }
}
