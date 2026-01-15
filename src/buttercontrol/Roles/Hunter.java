package buttercontrol.Roles;

import battlecode.common.*;
import buttercontrol.Utils.*;

public class Hunter extends Globals {
    // Cat attacking micro
    public static MapLocation cat = null;
    public static Direction catDir = Direction.CENTER;
    public static int unknownRounds = 0;

    public static boolean run () throws GameActionException {
        if (rc.readSharedArray(62) == 0 || !rc.isCooperation()) return false;
        // Maintain cat position
        unknownRounds += 1;
        for (RobotInfo bot:nearbyRobots) if (bot.getType() == UnitType.CAT) {
            if (bot.getID()%1024 == rc.readSharedArray(62)) {
                System.out.println("Target seen");
                cat = bot.getLocation();
                catDir = bot.getDirection();
                unknownRounds = 0;
                Comms.updatePreyLoc(cat);
                break;
            }
        }
        // Get the latest information if possible
        MapLocation possible = Comms.getPreyLoc();
        if (unknownRounds > 0 && possible.x > -1 && rc.getLocation().distanceSquaredTo(possible) < 20) {
            cat = possible;
            if (unknownRounds > 2) catDir = Direction.CENTER;
            unknownRounds = 2;
        }
        // If we see 2 hunters that are closer, ignore
        int better = 0;
        boolean override = false;
        if (cat != null) {
            for (RobotInfo bot : nearbyRobots) {
                if (bot.getTeam() == myTeam) {
                    if (bot.getType() == UnitType.RAT_KING) {
                        override = true;
                    } else {
                        if (rc.getLocation().distanceSquaredTo(cat) > bot.getLocation().distanceSquaredTo(cat))
                            better += 1;
                    }
                }
            }
        }
        if (!override && better > 1) return false;
        if (cat != null && unknownRounds > 0 && rc.getLocation().isWithinDistanceSquared(cat, 4)) {
            Direction dir = rc.getDirection();
            if (rc.canTurn(dir.rotateLeft().rotateLeft())) Vision.turn(dir.rotateLeft().rotateLeft());
            else if (rc.canTurn(dir.rotateRight().rotateRight())) Vision.turn(dir.rotateRight().rotateRight());
            unknownRounds += 1;
        }
        // Get at most 4 hunters
        if (cat == null || unknownRounds > 6) return false;
        Comms.squeakNonsense();
        rc.setIndicatorDot(rc.getLocation(), 255, 255, 0);
        // Place traps only adjacent to the cat
        Direction dir = rc.getLocation().directionTo(cat);
        if (rc.getLocation().add(dir).isAdjacentTo(cat) && unknownRounds == 0) {
            if (rc.canPlaceCatTrap(rc.getLocation().add(dir))) {
                rc.placeCatTrap(rc.getLocation().add(dir));
                return true;
            }
        }
        // Turn if cannot currently see
        Attack.attackType(UnitType.CAT);
        if (unknownRounds > 0 || rc.getLocation().distanceSquaredTo(cat) > 13 || catDir == Direction.CENTER) {
            Navigator.moveTo(cat, true);
            if (rc.isActionReady()) Attack.attackType(UnitType.CAT);
        } else {
            // Try to move behind the cat
            if (rc.onTheMap(cat.add(catDir))) {
                Vision.cantTurn = true;
                Navigator.moveTo(cat.add(catDir), true);
            } else Navigator.moveTo(cat, true);
            if (rc.isActionReady()) Attack.attackType(UnitType.CAT);
        }
        return true;
    }
}
