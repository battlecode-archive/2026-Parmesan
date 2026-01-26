package squeakyOldTrap.Utils;

import battlecode.common.Direction;
import battlecode.common.MapLocation;

public class CatsAreWalls extends Globals {

    public static void pretend (MapLocation loc9) {
        MapLocation loc8 = loc9.add(Direction.WEST);
        MapLocation loc4 = loc8.add(Direction.NORTH);
        MapLocation loc0 = loc4.add(Direction.NORTH);
        MapLocation loc12 = loc8.add(Direction.SOUTH);
        MapLocation loc1 = loc0.add(Direction.EAST);
        MapLocation loc2 = loc1.add(Direction.EAST);
        MapLocation loc3 = loc2.add(Direction.EAST);
        MapLocation loc5 = loc4.add(Direction.EAST);
        MapLocation loc6 = loc5.add(Direction.EAST);
        MapLocation loc7 = loc6.add(Direction.EAST);
        MapLocation loc10 = loc9.add(Direction.EAST);
        MapLocation loc11 = loc10.add(Direction.EAST);
        MapLocation loc13 = loc12.add(Direction.EAST);
        MapLocation loc14 = loc13.add(Direction.EAST);
        MapLocation loc15 = loc14.add(Direction.EAST);
        if (rc.onTheMap(loc0)) Vision.hasCat[loc0.x] |= 1L << loc0.y;
        if (rc.onTheMap(loc1)) Vision.hasCat[loc1.x] |= 1L << loc1.y;
        if (rc.onTheMap(loc2)) Vision.hasCat[loc2.x] |= 1L << loc2.y;
        if (rc.onTheMap(loc3)) Vision.hasCat[loc3.x] |= 1L << loc3.y;
        if (rc.onTheMap(loc4)) Vision.hasCat[loc4.x] |= 1L << loc4.y;
        Vision.hasCat[loc5.x] |= 1L << loc5.y;
        Vision.hasCat[loc6.x] |= 1L << loc6.y;
        if (rc.onTheMap(loc7)) Vision.hasCat[loc7.x] |= 1L << loc7.y;
        if (rc.onTheMap(loc8)) Vision.hasCat[loc8.x] |= 1L << loc8.y;
        Vision.hasCat[loc9.x] |= 1L << loc9.y;
        Vision.hasCat[loc10.x] |= 1L << loc10.y;
        if (rc.onTheMap(loc11)) Vision.hasCat[loc11.x] |= 1L << loc11.y;
        if (rc.onTheMap(loc12)) Vision.hasCat[loc12.x] |= 1L << loc12.y;
        if (rc.onTheMap(loc13)) Vision.hasCat[loc13.x] |= 1L << loc13.y;
        if (rc.onTheMap(loc14)) Vision.hasCat[loc14.x] |= 1L << loc14.y;
        if (rc.onTheMap(loc15)) Vision.hasCat[loc15.x] |= 1L << loc15.y;
    }

    public static void unpretend (MapLocation loc9) {
        MapLocation loc8 = loc9.add(Direction.WEST);
        MapLocation loc4 = loc8.add(Direction.NORTH);
        MapLocation loc0 = loc4.add(Direction.NORTH);
        MapLocation loc12 = loc8.add(Direction.SOUTH);
        MapLocation loc1 = loc0.add(Direction.EAST);
        MapLocation loc2 = loc1.add(Direction.EAST);
        MapLocation loc3 = loc2.add(Direction.EAST);
        MapLocation loc5 = loc4.add(Direction.EAST);
        MapLocation loc6 = loc5.add(Direction.EAST);
        MapLocation loc7 = loc6.add(Direction.EAST);
        MapLocation loc10 = loc9.add(Direction.EAST);
        MapLocation loc11 = loc10.add(Direction.EAST);
        MapLocation loc13 = loc12.add(Direction.EAST);
        MapLocation loc14 = loc13.add(Direction.EAST);
        MapLocation loc15 = loc14.add(Direction.EAST);
        if (rc.onTheMap(loc0)) Vision.hasCat[loc0.x] &= ~(1L << loc0.y);
        if (rc.onTheMap(loc1)) Vision.hasCat[loc1.x] &= ~(1L << loc1.y);
        if (rc.onTheMap(loc2)) Vision.hasCat[loc2.x] &= ~(1L << loc2.y);
        if (rc.onTheMap(loc3)) Vision.hasCat[loc3.x] &= ~(1L << loc3.y);
        if (rc.onTheMap(loc4)) Vision.hasCat[loc4.x] &= ~(1L << loc4.y);
        Vision.hasCat[loc5.x] &= ~(1L << loc5.y);
        Vision.hasCat[loc6.x] &= ~(1L << loc6.y);
        if (rc.onTheMap(loc7)) Vision.hasCat[loc7.x] &= ~(1L << loc7.y);
        if (rc.onTheMap(loc8)) Vision.hasCat[loc8.x] &= ~(1L << loc8.y);
        Vision.hasCat[loc9.x] &= ~(1L << loc9.y);
        Vision.hasCat[loc10.x] &= ~(1L << loc10.y);
        if (rc.onTheMap(loc11)) Vision.hasCat[loc11.x] &= ~(1L << loc11.y);
        if (rc.onTheMap(loc12)) Vision.hasCat[loc12.x] &= ~(1L << loc12.y);
        if (rc.onTheMap(loc13)) Vision.hasCat[loc13.x] &= ~(1L << loc13.y);
        if (rc.onTheMap(loc14)) Vision.hasCat[loc14.x] &= ~(1L << loc14.y);
        if (rc.onTheMap(loc15)) Vision.hasCat[loc15.x] &= ~(1L << loc15.y);
    }

}
