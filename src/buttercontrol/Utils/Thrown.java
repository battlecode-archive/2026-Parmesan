package microtester.Utils;

<<<<<<<< HEAD:src/buttercontrol/Utils/Thrown.java

========
>>>>>>>> origin/main:src/microtester/Utils/AdditionalClasses.java
import battlecode.common.Direction;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;

public class Thrown {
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
