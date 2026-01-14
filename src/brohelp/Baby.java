package brohelp;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;
import battlecode.common.Team;
import brohelp.Roles.AntiCat;
import brohelp.Roles.Miner;
import brohelp.Roles.Rush;
import brohelp.Utils.*;

public class Baby extends Globals {

    static MapLocation spawn = null;
    static boolean explorer = false;
//    public static int privateSym = 0;
    static int lastKnownHP = -1;
    static int noCombat = 0;

    public static void run () throws GameActionException {
        if(rc.getRoundNum()==22){
            System.out.println("hi");
        }
        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();
            lastKnownHP = rc.getHealth();

            if (rc.getID() % 2 == 0) {
                explorer = true;
            }
        }
        // update last known damage
        if (rc.getHealth() < lastKnownHP) {
            lastKnownHP = rc.getHealth();
            noCombat = 0;
        } else {
            noCombat ++;
        }
        MapLocation catLoc = null;
        for (RobotInfo ri : rc.senseNearbyRobots(rc.getType().visionConeRadiusSquared, Team.NEUTRAL)) {
            if (rc.getLocation().isWithinDistanceSquared(ri.location, ri.getType().visionConeRadiusSquared, ri.getDirection(), ri.getType().visionConeAngle)) {
                catLoc = ri.location;
                break;
            }
        }

        // check for emergency mode
        if (rc.readSharedArray(60) > 0 && rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            return;
        }

        if (noCombat > pacifistRounds) {
            explorer = true;
        }

        Attack.attack(rc);
        if (catLoc != null && AntiCat.run(catLoc)) {
            // lmao do nothing here
        } else if (Miner.shouldBeMiner() && enemyRobots.length==0) {
            Miner.run();
            if (Miner.returningToKing) hasSqueaked = true;
        } else if (explorer && enemyRobots.length==0) {
            Movement.explore();
        } else {
            Rush.run(spawn);
        }

        // symmetry stuff
        Symmetry.updateSymmetryFromGlobal();
        Symmetry.updateNearbySymmetry();
        Symmetry.hearNearbySymmetrySqueaks();
        Symmetry.commSymmetryToNearby();

        // squeak to draw cat attention
        if (rc.canTurn() && enemyRobots.length==0) Vision.turn(Vision.bestTurn());
    }
}