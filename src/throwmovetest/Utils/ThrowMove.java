package throwmovetest.Utils;

import battlecode.common.*;

public class ThrowMove extends Globals {
    public static boolean toThrow = false;
    public static boolean isSafeToThrow () throws GameActionException {
        MapLocation loc = rc.getLocation();
        Direction dir = rc.getDirection();
        loc = loc.add(dir);
        if (!rc.canSenseLocation(loc) || !rc.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!rc.canSenseLocation(loc) || !rc.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        loc = loc.add(dir);
        if (!Vision.canSenseLocation(loc) || !Vision.sensePassability(loc)) return false;
        return true;
    }
    public static void run () throws GameActionException {
        if (toThrow) {
            if (isSafeToThrow() && rc.canThrowRat()) {
                rc.throwRat();
                System.out.println("Throw!!!!!!!!!!!!!!!!!!!!!!");
                toThrow = false;
            }
        } else if (rc.isActionReady()) {
            for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
                MapLocation source = msg.getSource();
                if (rc.canCarryRat(source)) {
                    int value = msg.getBytes();
                    if (8 <= value && value < 16 && value == 7 + rc.getDirection().getDirectionOrderNum()) {
                        if (isSafeToThrow()) {
                            rc.carryRat(source);
                            toThrow = true;
                        }
                        break;
                    } /*else if (16 <= value && value < 24 && value == 15 + rc.getDirection().getDirectionOrderNum()) {

                    }*/
                }
            }
        }
    }
    public static void tryBeThrown () throws GameActionException {
        if (Navigator.roundsSinceMovingCloserToTarget == 0 && rc.getHealth() > 50) {
            //System.out.println("Throw me!");
            Comms.askToBeThrown(Navigator.bellmanFordDirection);
        }
    }
}
