package squeaky;

import battlecode.common.*;
import squeaky.Roles.*;
import squeaky.Utils.*;

public class Baby extends Globals {

    public static boolean isNewKing = false;

    static MapLocation spawn = null;
    public static boolean explorer = false;
    static boolean pacifist = false;
//    public static int privateSym = 0;
    static int lastKnownHP = -1;
    static int noCombat = 0;
    public static void run () throws GameActionException {
        // newborn
        if (spawn == null) {
            spawn = rc.getLocation();
            lastKnownHP = rc.getHealth();

            if (rc.getID() % 2 < 1 || rc.getRoundNum() >= midgame) {
                explorer = true;
            }
        }

        // disintegration to disarm opponent
        if (rc.isBeingCarried()) {
            if (rc.getHealth() <= disintegrationHP) {
                rc.disintegrate();
                return;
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
            pacifist = true;
        } else {
            pacifist = false;
        }

        boolean didAttack = Attack.attack();

        if (!didAttack) {
            if (isNewKing) {
                Multiking.run();
            } else {

                if (enemyRobots.length == 0 && closestEnemy == null) Hunter.run();

                if (catLoc != null && AntiCat.run(catLoc)) {
                    // lmao do nothing here
                } else if (Miner.shouldBeMiner() && enemyRobots.length == 0) {
                    Miner.run();
                    if (Miner.returningToKing) hasSqueaked = true;
                    rc.setIndicatorString("MINE");
                    Vision.turnJustBecause();
                } else if ((pacifist || explorer) && enemyRobots.length == 0) {
                    rc.setIndicatorString("EXPLORE");
                    Movement.explore();
                    Vision.turnJustBecause();
                } else {
                    rc.setIndicatorString("RUSH");
                    Rush.run(spawn);
                    if (explorer)
                        Movement.explore();
                    Vision.turnJustBecause();
                }
            }
        }

        if (closestEnemy == null || rc.getLocation().distanceSquaredTo(closestEnemy.location) > 8) {
            if (rc.getRawCheese() < maxCheese) {
                for (int i = 0; i < 9; i++) {
                    if (rc.canPickUpCheese(rc.getLocation().add(Direction.DIRECTION_ORDER[i]))) {
                        rc.pickUpCheese(rc.getLocation().add(Direction.DIRECTION_ORDER[i]));
                        break;
                    }
                }
            }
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