package testABtesttest.Utils.AdditionalClasses;

import battlecode.common.MapInfo;

public class MapKnown {
    public boolean isWall, isDirt, hasCheeseMine;
    public MapKnown (MapInfo mi) {
        isWall = mi.isWall();
        isDirt = mi.isDirt();
        hasCheeseMine = mi.hasCheeseMine();
    }
    public MapKnown() {
        isWall = isDirt = hasCheeseMine = false;
    }
}