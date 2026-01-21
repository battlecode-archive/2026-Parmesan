package microbot.Utils;

import battlecode.common.*;
import microbot.Roles.Rush;
import microbot.Utils.Vision;

import static java.lang.Math.min;


public class Attack extends Globals {
    // return true if actually attacked
    public static RobotInfo enemy = null;
    public static int unknown = 0;

    static int holdingRounds = 0;
    static int roundsBeingHeld = 0;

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

    public static RobotInfo lastKnown = null;
    public static int lastRound = 0;

    public static boolean attack () throws GameActionException {
        if(rc.getCarrying()!=null)
            gunner();
        if(rc.isBeingCarried())
            roundsBeingHeld++;
        else
            roundsBeingHeld = 0;
        if (roundsBeingHeld > 2) rc.disintegrate();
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
        if (rc.getHealth() > enemy.getHealth() && rc.isActionReady() && rc.isMovementReady() && rc.getCarrying() == null) {
            Direction dir = rc.getLocation().directionTo(enemy.getLocation());
            MapLocation dest = rc.getLocation().add(dir);
            if (dest.isAdjacentTo(enemyLoc) && rc.canMove(dir) && dest != enemyLoc && rc.canSenseRobotAtLocation(enemyLoc)) {
                rc.move(dir);
                rc.carryRat(enemyLoc);
                return true;
            }
        }

        // Try move into blind spot + pick up combo
        if (rc.isMovementReady() && rc.isTurningReady() && rc.isActionReady() && rc.getCarrying() == null) {
            for (MapLocation m:blindSpot(enemy)) if (rc.getLocation().isAdjacentTo(m)) {
                // ez combo ggs
                if (!rc.canMove(rc.getLocation().directionTo(m))) continue;
                rc.move(rc.getLocation().directionTo(m));
                if (!rc.canSenseRobot(enemy.ID)) rc.turn(rc.getLocation().directionTo(enemy.getLocation()));
                if (rc.canSenseRobot(enemy.ID) && rc.canCarryRat(enemy.getLocation())) {
                    rc.carryRat(enemy.getLocation());
                    return true;
                }
            }
        }

        // Move into their blind spot haha if they are strafing
        if (rc.getRoundNum() - lastRound == 1 && rc.getCarrying() == null) {
            // check for strafing conditions
            if (enemyLoc != lastKnown.getLocation() && enemy.getID() == lastKnown.getID() && rc.isMovementReady() && rc.isTurningReady()) {
                // direction of movement
                Direction dir = lastKnown.getLocation().directionTo(enemyLoc);
                if (dir != enemy.getDirection() && dir != lastKnown.getDirection()) {
                    rc.setIndicatorString("THEY STRAFED!!");
                    // they strafed ggs ez W
                    // if we face them front on we just win
                    MapLocation m1 = new MapLocation(enemyLoc.x, enemyLoc.y+1);
                    MapLocation m2 = new MapLocation(enemyLoc.x, enemyLoc.y-1);
                    MapLocation m3 = new MapLocation(enemyLoc.x+1, enemyLoc.y);
                    MapLocation m4 = new MapLocation(enemyLoc.x-1, enemyLoc.y);
                    for (MapLocation attempt:new MapLocation[]{m1, m2, m3, m4}) if (rc.getLocation().isAdjacentTo(attempt)) {
                        Direction dirr = rc.getLocation().directionTo(attempt);
                        if (!isWithinVision(attempt, dirr, enemyLoc, 2)) continue;
                        if (!rc.canMove(rc.getLocation().directionTo(attempt))) continue;
                        if (dirr != rc.getDirection()) rc.turn(dirr);
                        rc.move(rc.getLocation().directionTo(attempt));
                        if (rc.canCarryRat(enemyLoc)) {
                            rc.carryRat(enemyLoc);
                        } else {
                            System.out.println("did not work?!?! why did i not pick up");
                        }
                    }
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
                if (rc.canMove(rc.getDirection().opposite())) {
                    rc.move(rc.getDirection().opposite());
                    rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
                }
            } else {
                rc.attack(enemyLoc);
            }
            // NEVER BACK DOWN (strafing is nearly a guaranteed loss)
            // step back once in a while
            if (rc.isMovementReady() && rng.nextInt(3) == 0 && rc.getLocation().distanceSquaredTo(enemyLoc) == 2) {
                if (rc.canMove(rc.getDirection().opposite())) rc.move(rc.getDirection().opposite());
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
            if (dir != rc.getDirection() && dir != Direction.CENTER) rc.turn(dir);
        }
        if (rc.canAttack(enemyLoc)) {
            // check how much to attack with
            if (rc.getHealth() > enemy.getHealth()) {
                System.out.println("WHY DID I NOT PICK UP??");
            }
            int diff = enemy.getHealth() - rc.getHealth();
            if (diff <= 12) {
                rc.attack(enemy.getLocation(), 2);
            } else if (diff == 13) {
                // we need a lot to come back
                rc.attack(enemy.getLocation(), 5);
            } else if (diff > 30 && rc.isActionReady() && rc.isMovementReady() && rc.canMove(rc.getDirection().opposite())) {
                // place a trap and move backwards
                rc.move(rc.getDirection().opposite());
                rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
            } else {
                rc.attack(enemyLoc);
            }
            // NEVER BACK DOWN (strafing is nearly a guaranteed loss)
            // step back once in a while
            if (rc.isMovementReady() && rng.nextInt(3) == 0 && rc.getLocation().distanceSquaredTo(enemyLoc) == 2) {
                if (rc.canMove(rc.getDirection().opposite())) rc.move(rc.getDirection().opposite());
            }
        }

        // ggs we won
        if (rc.getCarrying() != null && rc.getCarrying().ID == enemy.ID) enemy = null;

        if (enemy != null && rc.canSenseRobot(enemy.getID())) lastKnown = enemy;
        else lastKnown = enemy;
        if (lastKnown != null) lastRound = rc.getRoundNum();

        return true;
    }

    // gunner code
    public static void gunner() throws GameActionException{
        holdingRounds++;
        if(rc.getCarrying()==null){
            holdingRounds=0;
            return;
        }
        rc.setIndicatorString("gunner");

        if(holdingRounds==9){
            //desperateThrow();
            Direction d = newBestThrowingDirection(rc.getCarrying());
            if(d!=null && rc.canTurn(d))
                Vision.turn(d);
            if(rc.canThrowRat())
                rc.throwRat();
            holdingRounds = 0;
            return;
        }
        if(rc.canThrowRat() && closestEnemyKing!=null){
            if(rc.getLocation().distanceSquaredTo(closestEnemyKing.location)<=15){
                if(rc.canTurn()) {
                    Vision.turn(rc.getLocation().directionTo(closestEnemyKing.location));
                    rc.throwRat();
                }
            }
        }
        if(!rc.isActionReady() && closestEnemy != null) {
            Direction dir = closestEnemy.location.directionTo(rc.getLocation());
            if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=15){
                MapLocation loc = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(loc))
                    rc.removeDirt(loc);
                if (rc.canMove(dir))
                    rc.move(dir);
            }
            dir = dir.rotateLeft();
            if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=15){
                MapLocation loc = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(loc))
                    rc.removeDirt(loc);
                if (rc.canMove(dir))
                    rc.move(dir);
            }
            dir = dir.rotateRight().rotateRight();
            if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=15){
                MapLocation loc = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(loc))
                    rc.removeDirt(loc);
                if (rc.canMove(dir))
                    rc.move(dir);
            }
            return;
        }
        rc.setIndicatorString("can shoot");
        //TODO move to frontline/ move in to throw
        if(closestEnemy!=null){
            for(int i = 0; i<8; i++){
                MapLocation x = closestEnemy.location.add(adjacentDirections[i]).add(adjacentDirections[i]);
                if(x.isAdjacentTo(rc.getLocation()) && rc.canTurn(rc.getLocation().directionTo(closestEnemy.location))){
                    Direction dir = rc.getLocation().directionTo(x);
                    MapLocation loc = rc.getLocation().add(dir);
                    if (rc.canRemoveDirt(loc))
                        rc.removeDirt(loc);
                    if (rc.canMove(dir)) {
                        rc.move(dir);
                        Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                        if (rc.canThrowRat()) {
                            rc.throwRat();
                            holdingRounds = 0;
                            return;
                        }
                    }
                }
            }
        }
        if(!rc.isActionReady())
            return;
        for(MapInfo pos: rc.senseNearbyMapInfos(-1)){
            if(pos.isWall()||pos.isDirt()){
                for(int i = 0; i<8; i++){
                    MapLocation x = pos.getMapLocation().add(adjacentDirections[i]).add(adjacentDirections[i]);
                    if(x.isAdjacentTo(rc.getLocation()) && rc.canTurn(rc.getLocation().directionTo(pos.getMapLocation()))){
                        Direction dir = rc.getLocation().directionTo(x);
                        MapLocation loc = rc.getLocation().add(dir);
                        if (rc.canRemoveDirt(loc))
                            rc.removeDirt(loc);
                        if (rc.canMove(dir)) {
                            rc.move(dir);
                            Vision.turn(rc.getLocation().directionTo(pos.getMapLocation()));
                            if (rc.canThrowRat()) {
                                rc.throwRat();
                                holdingRounds = 0;
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public static Direction newBestThrowingDirection(RobotInfo enemy) throws GameActionException {
        Direction best = null;
        int score = 0;
        for(Direction dir: Direction.allDirections()){
            if(dir == Direction.CENTER)
                continue;
            MapLocation x = rc.getLocation();
            for(int i = 0; i<8; i++) {
                x = x.add(dir);
                if(!rc.onTheMap(x)){
                    if(score<=28-i*4){
                        score = 28-i*4;
                        best = dir;
                    }
                    break;
                }
                if (!rc.canSenseLocation(x))
                    break;
                MapInfo info = rc.senseMapInfo(x);
                if (!info.isPassable()) {
                    if (info.isWall()) {
                        if (score <= min(enemy.health,28-i*4)) {
                            score = min(enemy.health,28-i*4);
                            best = dir;
                        }
                    } else if (info.isDirt()) {
                        if (score <= min(enemy.health,28-i*4)) {
                            score = min(enemy.health,28-i*4);
                            best = dir;
                        }
                    }
                    break;
                }else if(rc.isLocationOccupied(x)){
                    RobotInfo bot = rc.senseRobotAtLocation(x);
                    if (bot.team == rc.getTeam() && score <= min(enemy.health,28-i*4) - min(bot.health,28-i*4)) {
                        score = min(enemy.health,28-i*4) - min(bot.health,28-i*4);
                        best = dir;
                    } else if (bot.team == rc.getTeam().opponent() && score <= min(enemy.health,28-i*4) + min(bot.health,28-i*4)) {
                        score = min(enemy.health,28-i*4) + min(bot.health,28-i*4);
                        best = dir;
                    }else if(bot.team==Team.NEUTRAL && score <= enemy.health) {
                        score = enemy.health;
                        best = dir;
                    }
                }
            }
        }

        return best;

    }

}
