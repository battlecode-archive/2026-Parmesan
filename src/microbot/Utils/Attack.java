package microbot.Utils;

import battlecode.common.*;
import microbot.Roles.Rush;

import static java.lang.Math.min;


public class Attack extends Globals {
    // return true if actually attacked
    public static RobotInfo enemy = null;
    public static int unknown = 0;

    public static MapLocation[] blindSpot (RobotInfo bad) {
        MapLocation m = bad.getLocation();
        MapLocation m1 = new MapLocation(m.x-1, m.y+1);
        MapLocation m2 = new MapLocation(m.x, m.y+1);
        MapLocation m3 = new MapLocation(m.x+1, m.y+1);
        MapLocation m4 = new MapLocation(m.x-1, m.y);
        MapLocation m5 = new MapLocation(m.x+1, m.y);
        MapLocation m6 = new MapLocation(m.x-1, m.y-1);
        MapLocation m7 = new MapLocation(m.x, m.y-1);
        MapLocation m8 = new MapLocation(m.x+1, m.y-1);
        return switch (bad.getDirection()) {
            case NORTH -> new MapLocation[]{m4, m5, m6, m7, m8};
            case NORTHEAST -> new MapLocation[]{m1, m4, m6, m7, m8};
            case EAST -> new MapLocation[]{m1, m2, m4, m6, m7};
            case SOUTHEAST -> new MapLocation[]{m1, m2, m3, m4, m6};
            case SOUTH -> new MapLocation[]{m1, m2, m3, m4, m5};
            case SOUTHWEST -> new MapLocation[]{m1, m2, m3, m5, m8};
            case WEST -> new MapLocation[]{m2, m3, m5, m7, m8};
            case NORTHWEST -> new MapLocation[]{m3, m5, m6, m7, m8};
            default -> new MapLocation[]{};
        };
    }

    public static boolean attack () throws GameActionException {
        if (enemy == null || unknown > 1) {
            // 1v1 the closest bot
            RobotInfo closest = null;
            for (RobotInfo bot:enemyRobots) if (bot.getLocation() != rc.getLocation()){
                if (closest == null || rc.getLocation().distanceSquaredTo(closest.getLocation()) > rc.getLocation().distanceSquaredTo(bot.getLocation())) {
                    closest = bot;
                }
            }
            if (closest != null || unknown > 1) enemy = closest;
        }
        if (enemy == null) return false;

        // Fun part: try to 1v1 someone now
        if (!rc.canSenseRobot(enemy.ID)) {
            // cannot sense (NOT GOOD)
            // turn towards it's last known direction
            Direction dir = rc.getLocation().directionTo(enemy.getLocation());
            if (dir != rc.getDirection()) {
                if (rc.canTurn(dir)) rc.turn(dir);
            } else {
                // either turn left or right
                Direction d = rc.getDirection();
                if (rc.canTurn()) {
                    if (rng.nextInt(2) == 0) rc.turn(d.rotateRight().rotateRight());
                    else rc.turn(d.rotateLeft().rotateLeft());
                }
            }
        }
        if (!rc.canSenseRobot(enemy.ID)) {
            unknown ++;
            if (rc.canMoveForward()) rc.moveForward();
            if (unknown >= 3) enemy = null;
            return true;
        }
        enemy = rc.senseRobot(enemy.ID);
        MapLocation enemyLoc = enemy.getLocation();

        // Try the dumb pickup sequence
        if (rc.canCarryRat(enemyLoc)) {
            rc.carryRat(enemyLoc);
            if (enemyRobots.length == 1 && rc.canMove(rc.getDirection().opposite())) rc.move(rc.getDirection().opposite());
            return true;
        }

        // If we have more HP, pick it up
        if (rc.getHealth() > enemy.getHealth() && rc.isActionReady() && rc.isMovementReady()) {
            Direction dir = rc.getLocation().directionTo(enemy.getLocation());
            MapLocation dest = rc.getLocation().add(dir);
            if (dest.isAdjacentTo(enemy.getLocation())) {
                rc.move(dir);
                rc.carryRat(enemy.getLocation());
                return true;
            }
        }

        // Try move into blind spot + pick up combo
        if (rc.isMovementReady() && rc.isTurningReady() && rc.isActionReady()) {
            for (MapLocation m:blindSpot(enemy)) if (rc.getLocation().isAdjacentTo(m)) {
                // ez combo ggs
                rc.move(rc.getLocation().directionTo(m));
                if (!rc.canSenseRobot(enemy.ID)) rc.turn(rc.getLocation().directionTo(enemy.getLocation()));
                if (rc.canSenseRobot(enemy.ID) && rc.canCarryRat(enemy.getLocation())) {
                    rc.carryRat(enemy.getLocation());
                    return true;
                }
            }
        }

        if (rc.canAttack(enemyLoc)) {
            // check how much to attack with
            if (rc.getHealth() > enemy.getHealth()) {
                System.out.println("WHY DID I NOT PICK UP??");
            }
            int diff = enemy.getHealth() - rc.getHealth();
            if (diff <= 11) {
                rc.attack(enemy.getLocation(), 2);
            } else if (diff == 12 || diff == 13) {
                // we need a lot to come back
                rc.attack(enemy.getLocation(), 5);
            } else if (diff > 30 && rc.isActionReady() && rc.isMovementReady()) {
                // place a trap and move backwards
                rc.move(rc.getDirection().opposite());
                rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
            } else {
                rc.attack(enemyLoc);
            }
            // NEVER BACK DOWN (strafing is nearly a guaranteed loss)
            // step back once in a while
            if (rc.isMovementReady() && rng.nextInt(3) == 0 && rc.getLocation().distanceSquaredTo(enemyLoc) == 2) {
                rc.move(rc.getDirection().opposite());
            }
        }
        // never move towards them if you need to strafe
        MapLocation next = rc.getLocation().add(rc.getDirection());
        if (next.distanceSquaredTo(enemyLoc) >= 2 && rc.getLocation().distanceSquaredTo(enemyLoc) > next.distanceSquaredTo(enemyLoc)) {
            // moves us closer
            if (rc.canMoveForward()) rc.moveForward();
        } else if (rc.getLocation().distanceSquaredTo(enemyLoc) >= 9 && rc.isMovementReady()) {
            // turn and move closer
            Direction dir = rc.getLocation().directionTo(enemyLoc);
            if (rc.canTurn()) rc.turn(dir);
            if (rc.canMoveForward()) rc.moveForward();
        }

        // Turn to face the enemy
        if (rc.canTurn()) {
            Direction dir = rc.getLocation().directionTo(enemyLoc);
            if (dir != rc.getDirection()) rc.turn(dir);
        }
        if (rc.canAttack(enemyLoc)) {
            // check how much to attack with
            if (rc.getHealth() > enemy.getHealth()) {
                System.out.println("WHY DID I NOT PICK UP??");
            }
            int diff = enemy.getHealth() - rc.getHealth();
            if (diff <= 11) {
                rc.attack(enemy.getLocation(), 2);
            } else if (diff == 12 || diff == 13) {
                // we need a lot to come back
                rc.attack(enemy.getLocation(), 5);
            } else if (diff > 30 && rc.isActionReady() && rc.isMovementReady()) {
                // place a trap and move backwards
                rc.move(rc.getDirection().opposite());
                rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
            } else {
                rc.attack(enemyLoc);
            }
            // NEVER BACK DOWN (strafing is nearly a guaranteed loss)
            // step back once in a while
            if (rc.isMovementReady() && rng.nextInt(3) == 0 && rc.getLocation().distanceSquaredTo(enemyLoc) == 2) {
                rc.move(rc.getDirection().opposite());
            }
        }

        return true;
    }

}
