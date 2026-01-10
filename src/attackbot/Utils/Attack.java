package attackbot.Utils;

import attackbot.Baby;
import battlecode.common.*;
import attackbot.Roles.Rush;
public class Attack extends Globals {

    public static Boolean trapType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;
        if (rc.getRawCheese() < 5) return false;
        if (rc.getGlobalCheese() - 5 < trapGlobalCheeseThreshold) return false;

        // TS UNFINISHED /////////////////////////////////

        // find attackable robot of type
        for (RobotInfo nearbyRobot : nearbyRobots) {
            if (nearbyRobot.getTeam() != rc.getTeam() && nearbyRobot.getType() == type) {
                // build a trap next to them if I can: CAT
                if (type == UnitType.CAT) {
                    // loop through directions starting from a random one
                    int st = rng.nextInt(8);
                    for (int i = 0; i < 8; i++) {
                        MapLocation adjLoc = nearbyRobot.getLocation().add(directions[(st + i) % 8]);
                        if (rc.canPlaceCatTrap(adjLoc)) {
                            rc.placeCatTrap(adjLoc);
                            return true;
                        }
                    }
                }
                // build a trap next to them if I can: RAT
                else {
                    if (rc.canPlaceRatTrap(nearbyRobot.getLocation())) {
                        rc.placeRatTrap(nearbyRobot.getLocation());
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public static Boolean trapKing() throws GameActionException {
        return trapType(UnitType.RAT_KING);
    }
    public static Boolean trapBaby() throws GameActionException {
        return trapType(UnitType.BABY_RAT);
    }
    public static Boolean trapCat() throws GameActionException {
        return trapType(UnitType.CAT);
    }

    public static boolean canPickUp(RobotController rc,MapLocation pos, RobotInfo enemy){
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return (d1.dx == d2.dx && d1.dy == -d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);
    }
    public static Direction bestThrowingDirection(RobotController rc) throws GameActionException {
        Direction best = null;
        int bestDis = Integer.MAX_VALUE;
        for(RobotInfo info: rc.senseNearbyRobots(-1,opponentTeam)){
            int dx = info.location.x-rc.getLocation().x;
            int dy = info.location.y-rc.getLocation().y;
            if(dx == 0 && bestDis>Math.abs(dy)){
                bestDis = Math.abs(dy);
                best = rc.getLocation().directionTo(info.location);
            } else if(dy ==0 && bestDis>Math.abs(dx)){
                bestDis = Math.abs(dx);
                best = rc.getLocation().directionTo(info.location);
            }else if(Math.abs(dx) == Math.abs(dy) && bestDis>Math.abs(dx)){
                bestDis = Math.abs(dx);
                best = rc.getLocation().directionTo(info.location);
            }
        }
        if(best!=null)
            return best;
        for(RobotInfo info: rc.senseNearbyRobots(-1,Team.NEUTRAL)){
            int dx = info.location.x-rc.getLocation().x;
            int dy = info.location.y-rc.getLocation().y;
            if(dx == 0 && bestDis>Math.abs(dy)){
                bestDis = Math.abs(dy);
                best = rc.getLocation().directionTo(info.location);
            } else if(dy ==0 && bestDis>Math.abs(dx)){
                bestDis = Math.abs(dx);
                best = rc.getLocation().directionTo(info.location);
            }else if(Math.abs(dx) == Math.abs(dy) && bestDis>Math.abs(dx)){
                bestDis = Math.abs(dx);
                best = rc.getLocation().directionTo(info.location);
            }
        }
        if(best!=null)
            return best;
        return rc.getLocation().directionTo(Rush.rush);
    }
    public static boolean attemptKidnap(RobotController rc) throws GameActionException{
        for(RobotInfo enemy: rc.senseNearbyRobots(-1,rc.getTeam().opponent())){
            if(enemy.type == UnitType.RAT_KING) continue;
            MapLocation myLoc = rc.getLocation();
            MapLocation eLoc = enemy.location;
            int d = myLoc.distanceSquaredTo(eLoc);

            if (d <= 4) {
                rc.setIndicatorString("kidnap?");
                // If can pick up
                if (rc.canCarryRat(enemy.location)) {
                    rc.carryRat(enemy.location);
                    Direction best = bestThrowingDirection(rc);
                    if(rc.canTurn(best)){
                        rc.turn(best);
                    }
                    if (rc.canThrowRat()) {
                        rc.throwRat();
                    }
                    return true;
                }

                // Can't pick up
                // Move diagonally so enemy can't see → rotate → pick up → throw
                for (Direction d1 : Direction.allDirections()) {
                    if(d1.dx ==0 ||d1.dy == 0) continue;

                    if (!rc.canMove(d1)) continue;

                    // enemy cannot see next tile
                    if (canPickUp(rc,rc.getLocation().add(d1),enemy)) {
                        rc.move(d1);

                        Direction face = rc.getLocation().directionTo(eLoc);
                        rc.setIndicatorLine(rc.getLocation(),rc.getLocation().add(face),0,0,0);
                        if (rc.canTurn(face)) Vision.turn(face);

                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            Direction best = bestThrowingDirection(rc);
                            if(rc.canTurn(best)){
                                rc.turn(best);
                            }
                            if (rc.canThrowRat()) {
                                rc.throwRat();
                            }
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    public static void attack() throws GameActionException {
        if(attemptKidnap(rc)){
            //can move
            return;
        }
        RobotInfo closest = null;
        for(RobotInfo info: rc.senseNearbyRobots(-1,opponentTeam)){
            if (closest == null || info.location.distanceSquaredTo(rc.getLocation())<closest.location.distanceSquaredTo(rc.getLocation()))
                closest = info;
            if(info.type != UnitType.RAT_KING && rc.canPlaceRatTrap(info.location.add(info.location.directionTo(rc.getLocation())))) {
                rc.placeRatTrap(info.location.add(info.location.directionTo(rc.getLocation())));
                if(rc.canMove(info.location.directionTo(rc.getLocation())))
                    rc.move(info.location.directionTo(rc.getLocation()));
            }
            if(rc.canAttack(info.location)){
                rc.attack(info.location);
                if(rc.getType() != UnitType.RAT_KING &&  rc.canMove(info.location.directionTo(rc.getLocation())))
                    rc.move(info.location.directionTo(rc.getLocation()));
            }
        }
        if(closest!=null){
            if(rc.canTurn() && rc.getLocation() != closest.location)
                Vision.turn(rc.getLocation().directionTo(closest.location));
            if(closest.location.distanceSquaredTo(rc.getLocation()) <= 8 && rc.canMove(closest.location.directionTo(rc.getLocation()))){
                rc.move(closest.location.directionTo(rc.getLocation()));
            }
        }
    }

    public static Boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        for (RobotInfo nearbyRobot : nearbyRobots) {
            if (nearbyRobot.getTeam() != rc.getTeam() && nearbyRobot.getType() == type) {
                // attack if can
                for (MapLocation loc : getRobotLocations(nearbyRobot.getLocation(), type)) {
                    if (rc.canAttack(loc)) {
                        rc.attack(loc);
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public static Boolean attackKing() throws GameActionException {
        return attackType(UnitType.RAT_KING);
    }
    public static Boolean attackBaby() throws GameActionException {
        return attackType(UnitType.BABY_RAT);
    }

    public static Boolean attackCat() throws GameActionException {
        return attackType(UnitType.CAT);
    }

    // Cat fighting micro

    public static boolean fightCat() throws GameActionException {
        if (Baby.lastKnownCat == null || Baby.timeBetween > 5) return false;
        // Want to face the cat
        Direction dir = rc.getLocation().directionTo(Baby.lastKnownCat);
        if (rc.canTurn(dir)) rc.turn(dir);
        // Update if applicable
        for (RobotInfo robot:rc.senseNearbyRobots(-1, Team.NEUTRAL)) {
            Baby.lastKnownCat = robot.getLocation();
            Baby.timeBetween = 0;
        }
        if (rc.canSenseRobotAtLocation(Baby.lastKnownCat)) {
            RobotInfo cat = rc.senseRobotAtLocation(Baby.lastKnownCat);
            if (rc.getLocation().isWithinDistanceSquared(cat.location, cat.getType().visionConeRadiusSquared, cat.getDirection(), cat.getType().visionConeAngle)) {
                if (rc.getGlobalCheese() + rc.getRawCheese() >= safeCheeseReserve) {
                    if (rc.canPlaceCatTrap(rc.getLocation().add(dir))) rc.placeCatTrap(rc.getLocation().add(dir));
                    dir = dir.rotateLeft();
                    if (rc.canPlaceCatTrap(rc.getLocation().add(dir))) rc.placeCatTrap(rc.getLocation().add(dir));
                    dir = dir.rotateRight();
                    dir = dir.rotateRight();
                    if (rc.canPlaceCatTrap(rc.getLocation().add(dir))) rc.placeCatTrap(rc.getLocation().add(dir));
                }
            }
            // try to stay close to avoid pounce
            Navigator.moveTo(Baby.lastKnownCat, false);
            if (rc.canAttack(cat.getLocation(), 2)) rc.attack(cat.getLocation(), 2);
        } else {
            Navigator.moveTo(Baby.lastKnownCat, false);
        }
        return true;
    }
}
