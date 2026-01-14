package buttercontrol;

import battlecode.common.*;
import buttercontrol.Roles.*;
import buttercontrol.Utils.*;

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
            if (rc.isMovementReady())
                rc.setIndicatorString("EXPLORE");
            Movement.explore();
        } else {
            Rush.run(spawn);
        }

        // Inform nearby allies of enemy information
        Comms.squeakEnemies();

        // symmetry stuff
        Symmetry.updateSymmetryFromGlobal();
        Symmetry.updateNearbySymmetry();
        Symmetry.hearNearbySymmetrySqueaks();
        Symmetry.commSymmetryToNearby();

        // squeak to draw cat attention
        //if (rc.canTurn() && enemyRobots.length==0) Vision.turn(Vision.bestTurn());
        //Attack.attack(rc);
    }
}