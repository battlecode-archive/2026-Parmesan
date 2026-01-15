package buttercontrol.Utils;

import battlecode.common.MapInfo;

public class MapKnown {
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
