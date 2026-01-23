package squeakytraprevert.Utils.AdditionalClasses;

import battlecode.common.MapInfo;

public class MapKnown {
    public boolean isWall, isDirt, hasCheeseMine, isReachable;
    public MapKnown (MapInfo mi) {
        isWall = mi.isWall();
        isDirt = mi.isDirt();
        hasCheeseMine = mi.hasCheeseMine();
        isReachable = false;
    }
    public MapKnown() {
        isWall = isDirt = hasCheeseMine = isReachable = false;
    }
}