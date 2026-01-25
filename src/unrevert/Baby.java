package unrevert;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;
import unrevert.Roles.Hunter;
import unrevert.Roles.Miner;
import unrevert.Roles.Multiking;
import unrevert.Utils.*;

public class Baby extends Globals {

    public static boolean isNewKing = false;
    static MapLocation spawn = null;
    public static boolean explorer = false;
    static boolean pacifist = false;
    static int roundsBeingHeld = 0;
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
        if(rc.isBeingCarried())
            roundsBeingHeld++;
        else
            roundsBeingHeld=0;
        if(roundsBeingHeld == 2 && squeaksReadLastRound >= 2 && rc.getHealth() < 50)
            rc.disintegrate();

        // update last known damage
        if (rc.getHealth() < lastKnownHP || rc.isBeingCarried() || rc.isBeingThrown()) {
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

        if (!rc.isBeingThrown() && !rc.isBeingCarried()) {

            if (Miner.returningToKing && enemyRobots.length == 0) {
                Miner.run();
                return;
            }
            if(squeaksReadLastRound>=6)
                System.out.println("can make king");
            boolean didAttack = Attack.attack();

            if (!didAttack) {


                // evade cats
                FastSet fst = new FastSet();
                for (RobotInfo cat: catRobots) {
                    MapLocation fakeID = new MapLocation(cat.getID()%64, (cat.getID()%4096)>>6);
                    if (!fst.contains(fakeID)) {
                        fst.add(fakeID);
                        CatsAreWalls.pretend(cat.location, cat.direction);
                    }
                }
                for (RobotInfo cat: catsLastTurn) {
                    MapLocation fakeID = new MapLocation(cat.getID()%64, (cat.getID()%4096)>>6);
                    if (!fst.contains(fakeID)) {
                        fst.add(fakeID);
                        CatsAreWalls.pretend(cat.location, cat.direction);
                        CatsAreWalls.pretend(cat.location.add(cat.direction), cat.direction);
                    }
                }



                if (isNewKing) {
                    Multiking.run();
                } else {

                    if (enemyRobots.length == 0 && closestEnemy == null) Hunter.run();

                    if (Miner.shouldBeMiner() && enemyRobots.length == 0) {
                        Miner.run();
                        if (Miner.returningToKing) hasSqueaked = true;
                        rc.setIndicatorString("MINE");
                        Vision.turnJustBecause();
                    } else {
                        rc.setIndicatorString("EXPLORE");
                        Movement.explore();
                        Vision.turnJustBecause();
                    }
                }

                // unevade cats
                fst = new FastSet();
                for (RobotInfo cat: catRobots) {
                    MapLocation fakeID = new MapLocation(cat.getID()%64, (cat.getID()%4096)>>6);
                    if (!fst.contains(fakeID)) {
                        fst.add(fakeID);
                        CatsAreWalls.unpretend(cat.location, cat.direction);
                    }
                }
                for (RobotInfo cat: catsLastTurn) {
                    MapLocation fakeID = new MapLocation(cat.getID()%64, (cat.getID()%4096)>>6);
                    if (!fst.contains(fakeID)) {
                        fst.add(fakeID);
                        CatsAreWalls.unpretend(cat.location, cat.direction);
                        CatsAreWalls.unpretend(cat.location.add(cat.direction), cat.direction);
                    }
                }


            }

            if (closestEnemy == null || rc.getLocation().distanceSquaredTo(closestEnemy.location) > 8) {
                if (rc.getRawCheese() < maxCheese) {
                    for (int i = 0; i < 9; i++) {
                        if (rc.canPickUpCheese(rc.getLocation().add(Direction.DIRECTION_ORDER[i]))) {
                            pickUpCheese(rc.getLocation().add(Direction.DIRECTION_ORDER[i]));
                            break;
                        }
                    }
                }
            }

            if (enemyRobots.length == 0 && closestEnemy == null) {
                for (Direction direction : Direction.DIRECTION_ORDER) {
                    if (rc.canAttack(rc.getLocation().add(direction))) {
                        rc.attack(rc.getLocation().add(direction));
                        break;
                    }
                }
            }

            MapLocation transferLoc = closestKing.add(closestKing.directionTo(rc.getLocation()));
            if (rc.canTransferCheese(transferLoc, rc.getRawCheese()))
                rc.transferCheese(transferLoc, rc.getRawCheese());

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