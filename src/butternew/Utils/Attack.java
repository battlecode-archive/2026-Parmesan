package butternew.Utils;

import battlecode.common.*;
import butternew.Roles.Rush;
import butternew.Utils.Globals;
import butternew.Utils.Vision;
/*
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

    public static boolean canPickUp(MapLocation pos, RobotInfo enemy){
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return (d1.dx == d2.dx && d1.dy == -d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);
    }
    public static boolean canGetPickedUp(MapLocation enemyPotentialPos, MapLocation pos, RobotInfo enemy, RobotController rc, Direction d2) {
        int d = pos.distanceSquaredTo(enemyPotentialPos);
        if (d > 2) return false;
        if (rc.getHealth() < enemy.health) return true;
        Direction d1 = pos.directionTo(enemyPotentialPos);
        return (d1.dx == d2.dx && d1.dy == -d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);

    }
    public static Direction bestThrowingDirection() throws GameActionException {
        Direction best = null;
        int bestDis = Integer.MAX_VALUE;
        for(RobotInfo info: rc.senseNearbyRobots(-1)){
            if(info.type == UnitType.RAT_KING && info.getTeam() == rc.getTeam().opponent()){best = rc.getLocation().directionTo(info.location); break;}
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
    public static boolean checkIfCanGetKidnap(MapLocation pos, Direction d,RobotInfo enemy) throws GameActionException {
        for(RobotInfo info: enemyRobots){
            if(info.location.distanceSquaredTo(pos)>8 || info.location.distanceSquaredTo(pos)==0 || enemy.location==info.location)
                continue;
            for(Direction dir: Direction.allDirections()){
                if((!rc.canSenseLocation(info.location.add(dir)) || !rc.isLocationOccupied(info.location.add(dir))) && canGetPickedUp(info.location.add(dir),pos,info,rc,d)){
                    return true;
                }
            }
        }
        return false;
    }
    public static void lockIn(RobotInfo enemy) throws GameActionException {
        Direction face = rc.getLocation().directionTo(enemy.location);
        rc.setIndicatorLine(rc.getLocation(),rc.getLocation().add(face),0,0,0);
        if (rc.canTurn(face)) Vision.turn(face);
    }
    public static void prioritizeKing() throws GameActionException{
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.health<20 && rc.canCarryRat(ally.location)){
                Direction d = bestThrowingDirection();
                if(d!=null) {
                    rc.carryRat(ally.location);
                    if (rc.canThrowRat() && rc.canTurn() || rc.getDirection() == d) {
                        rc.turn(d);
                        if(rc.canThrowRat())
                            rc.throwRat();
                    }
                }
            }
        }
        for(RobotInfo enemy: enemyRobots){
            if(enemy.type == UnitType.RAT_KING){
                for(Direction dir: Direction.cardinalDirections()){
                    MapLocation adj = enemy.location.add(dir).add(dir);
                    if(rc.canPlaceRatTrap(adj)){
                        rc.placeRatTrap(adj);
                    }
                }
                if(rc.canAttack(enemy.location)){
                    rc.attack(enemy.location);
                }
                for(Direction dir: Direction.allDirections()){
                    if(rc.canAttack(enemy.location.add(dir)))
                        rc.attack(enemy.location.add(dir));
                }
                if(rc.canMove(rc.getLocation().directionTo(enemy.location))){
                    rc.move(rc.getLocation().directionTo(enemy.location));
                }
            }
        }
    }
    public static boolean attemptKidnap(RobotController rc) throws GameActionException{
        for(RobotInfo enemy: rc.senseNearbyRobots(-1,rc.getTeam().opponent())){
            if(enemy.type == UnitType.RAT_KING) continue;
            if(enemy.health<=10 && rc.canAttack(enemy.location)){
                rc.attack(enemy.location);
                continue;
            }else if(enemy.health<=10 && rc.canMove(rc.getLocation().directionTo(enemy.location)) && rc.isActionReady()){
                rc.move(rc.getLocation().directionTo(enemy.location));
                if(rc.canAttack(enemy.location)){
                    rc.attack(enemy.location);
                }
                continue;
            }
            MapLocation myLoc = rc.getLocation();
            MapLocation eLoc = enemy.location;
            int d = myLoc.distanceSquaredTo(eLoc);

            if (d <= 8) {
                rc.setIndicatorString("kidnap?");
                // If can pick up
                if (rc.canCarryRat(enemy.location)) {
                    rc.carryRat(enemy.location);
                    Direction best = bestThrowingDirection();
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
                    if (canPickUp(rc.getLocation().add(d1),enemy) && !checkIfCanGetKidnap(rc.getLocation().add(d1),d1,enemy)) {
                        rc.move(d1);

                        Direction face = rc.getLocation().directionTo(eLoc);
                        rc.setIndicatorLine(rc.getLocation(),rc.getLocation().add(face),0,0,0);
                        if (rc.canTurn(face)) Vision.turn(face);

                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            Direction best = bestThrowingDirection();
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
    public static void attack(RobotController rc) throws GameActionException {
        if(rc.canThrowRat()){
            Direction best = bestThrowingDirection();
            if(best!=null && rc.canTurn(best)){
                rc.turn(best);
            }
            if (rc.canThrowRat()) {
                rc.throwRat();
            }
        }
        if(attemptKidnap(rc)){
            //can move
            return;
        }
        if(attemptKidnap(rc)){
            //can move
            return;
        }
        prioritizeKing();
        RobotInfo closest = null;
        for(RobotInfo info: rc.senseNearbyRobots(-1,opponentTeam)){
            if (closest == null || info.location.distanceSquaredTo(rc.getLocation())<closest.location.distanceSquaredTo(rc.getLocation()))
                closest = info;
            if(info.type != UnitType.RAT_KING && rc.canPlaceRatTrap(info.location.add(info.location.directionTo(rc.getLocation())))) {
                rc.placeRatTrap(info.location.add(info.location.directionTo(rc.getLocation())));
                if(rc.canMove(info.location.directionTo(rc.getLocation())))
                    rc.move(info.location.directionTo(rc.getLocation()));
            }
        }
        if(closest!=null){
            if(rc.canAttack(closest.location))
                rc.attack(closest.location);
            if(rc.canTurn() || rc.getLocation().add(rc.getLocation().directionTo(closest.location)).directionTo(closest.location).equals(rc.getDirection()) ) {
                if (rc.canMove(rc.getLocation().directionTo(closest.location)) && closest.direction!=closest.location.directionTo(rc.getLocation())) {
                    rc.move(rc.getLocation().directionTo(closest.location));
                }else if(rc.getLocation().distanceSquaredTo(closest.location)<8 &&  rc.canMove(closest.location.directionTo(rc.getLocation())) && closest.direction==closest.location.directionTo(rc.getLocation())){
                    rc.move(closest.location.directionTo(rc.getLocation()));
                }
                if(rc.canTurn())
                    Vision.turn(rc.getLocation().directionTo(closest.location));

            }
        }
    }


    public static Boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        if (type.equals(UnitType.CAT)) {
            for (RobotInfo nearbyRobot:nearbyRobots) if (nearbyRobot.getTeam() == Team.NEUTRAL) {
                if (rc.canAttack(nearbyRobot.location)) {
                    rc.attack(nearbyRobot.location);
                    break;
                }
            }
        } else {
            for (RobotInfo nearbyRobot : enemyRobots) {
                if (nearbyRobot.getType() == type) {
                    // attack if can
                    int boost = 1;
                    if (type == UnitType.RAT_KING) {
                        if (rc.getAllCheese() >= 50) boost = 5;
                    } else if (rc.getAllCheese() < safeCheeseReserve/2) boost = 0;
                    else {
                        if (nearbyRobot.getHealth() <= 10) boost = 0;
                        else if (nearbyRobot.getHealth() == 12) boost = 2;
                        else if (nearbyRobot.getHealth() == 13) boost = 5;
                    }
                    for (MapLocation loc : getRobotLocations(nearbyRobot.getLocation(), type)) {
                        if (rc.canAttack(loc, boost)) {
                            rc.setIndicatorString("Boost: " + boost);
                            rc.attack(loc, boost);
                            return true;
                        }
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

}
*/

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
    public static boolean canPickUp(MapLocation pos, RobotInfo enemy){
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return (d1.dx == d2.dx && d1.dy == -d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);
    }
    public static Direction bestThrowingDirection() throws GameActionException {
        Direction best = null;
        int bestDis = Integer.MAX_VALUE;
        for(RobotInfo info: rc.senseNearbyRobots(-1)){
            if(info.type == UnitType.RAT_KING && info.getTeam() == rc.getTeam().opponent()){best = rc.getLocation().directionTo(info.location); break;}
            if(info.getTeam() == rc.getTeam()) continue;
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
    public static void lockIn(RobotInfo enemy) throws GameActionException {
        Direction face = rc.getLocation().directionTo(enemy.location);
        rc.setIndicatorLine(rc.getLocation(),rc.getLocation().add(face),0,0,0);
        if (rc.canTurn(face)) Vision.turn(face);
    }
    public static void prioritizeKing() throws GameActionException{
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.health<20 && rc.canCarryRat(ally.location)){
                Direction d = bestThrowingDirection();
                if(d!=null) {
                    rc.carryRat(ally.location);
                    if (rc.canThrowRat() && rc.canTurn() || rc.getDirection() == d) {
                        rc.turn(d);
                        if(rc.canThrowRat())
                            rc.throwRat();
                    }
                }
            }
        }
        for(RobotInfo enemy: enemyRobots){
            if(enemy.type == UnitType.RAT_KING){
                for(Direction dir: Direction.cardinalDirections()){
                    MapLocation adj = enemy.location.add(dir).add(dir);
                    if(rc.canPlaceRatTrap(adj)){
                        rc.placeRatTrap(adj);
                    }
                }
                if(rc.canAttack(enemy.location)){
                    rc.attack(enemy.location);
                }
                for(Direction dir: Direction.allDirections()){
                    if(rc.canAttack(enemy.location.add(dir)))
                        rc.attack(enemy.location.add(dir));
                }
                if(rc.canMove(rc.getLocation().directionTo(enemy.location))){
                    rc.move(rc.getLocation().directionTo(enemy.location));
                }
            }
        }
    }

    public static boolean attemptKidnap(RobotController rc) throws GameActionException{
        for(RobotInfo enemy: rc.senseNearbyRobots(-1,rc.getTeam().opponent())){
            if(enemy.type == UnitType.RAT_KING) continue;
            if(enemy.health<=10 && rc.canAttack(enemy.location)){
                rc.attack(enemy.location);
                continue;
            }else if(enemy.health<=10 && rc.canMove(rc.getLocation().directionTo(enemy.location)) && rc.isActionReady()){
                rc.move(rc.getLocation().directionTo(enemy.location));
                if(rc.canAttack(enemy.location)){
                    rc.attack(enemy.location);
                }
                continue;
            }
            MapLocation myLoc = rc.getLocation();
            MapLocation eLoc = enemy.location;
            int d = myLoc.distanceSquaredTo(eLoc);

            if (d <= 8) {
                rc.setIndicatorString("kidnap?");
                // If can pick up
                if (rc.canCarryRat(enemy.location)) {
                    rc.carryRat(enemy.location);
                    Direction best = bestThrowingDirection();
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
                    if (canPickUp(rc.getLocation().add(d1),enemy)) {
                        rc.move(d1);

                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            Direction best = bestThrowingDirection();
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
    public static void attack(RobotController rc) throws GameActionException {
        if(rc.canThrowRat()){
            Direction best = bestThrowingDirection();
            if(best!=null && rc.canTurn(best)){
                Vision.turn(best);
            }
            if (rc.canThrowRat()) {
                rc.throwRat();
            }
        }
        if(attemptKidnap(rc)){
            //can move
            return;
        }
        prioritizeKing();
        RobotInfo closest = null;
        for(RobotInfo info:enemyRobots) {
            if (closest == null || info.location.distanceSquaredTo(rc.getLocation())<closest.location.distanceSquaredTo(rc.getLocation()))
                closest = info;
            if(info.type != UnitType.RAT_KING && rc.canPlaceRatTrap(info.location.add(info.location.directionTo(rc.getLocation())))) {
                rc.placeRatTrap(info.location.add(info.location.directionTo(rc.getLocation())));
                if(rc.canMove(info.location.directionTo(rc.getLocation())))
                    rc.move(info.location.directionTo(rc.getLocation()));
            }
        }
        if(closest!=null){
            if(rc.canAttack(closest.location))
                rc.attack(closest.location);
            if(rc.canTurn() || rc.getLocation().add(rc.getLocation().directionTo(closest.location)).directionTo(closest.location).equals(rc.getDirection()) ) {
                if (rc.canMove(rc.getLocation().directionTo(closest.location)) && closest.direction!=closest.location.directionTo(rc.getLocation())) {
                    rc.move(rc.getLocation().directionTo(closest.location));
                }else if(rc.getLocation().distanceSquaredTo(closest.location)<8 &&  rc.canMove(closest.location.directionTo(rc.getLocation())) && closest.direction==closest.location.directionTo(rc.getLocation())){
                    rc.move(closest.location.directionTo(rc.getLocation()));
                }
                if(rc.canTurn())
                    Vision.turn(rc.getLocation().directionTo(closest.location));

            }
        }
    }


    public static Boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        if (type.equals(UnitType.CAT)) {
            for (RobotInfo nearbyRobot:nearbyRobots) if (nearbyRobot.getTeam() == Team.NEUTRAL) {
                if (rc.canAttack(nearbyRobot.location)) {
                    rc.attack(nearbyRobot.location);
                    break;
                }
            }
        } else {
            for (RobotInfo nearbyRobot : enemyRobots) {
                if (nearbyRobot.getType() == type) {
                    // attack if can
                    int boost = 1;
                    if (type == UnitType.RAT_KING) {
                        if (rc.getAllCheese() >= 50) boost = 5;
                    } else if (rc.getAllCheese() < safeCheeseReserve/2) boost = 0;
                    else {
                        if (nearbyRobot.getHealth() <= 10) boost = 0;
                        else if (nearbyRobot.getHealth() == 12) boost = 2;
                        else if (nearbyRobot.getHealth() == 13) boost = 5;
                    }
                    for (MapLocation loc : getRobotLocations(nearbyRobot.getLocation(), type)) {
                        if (rc.canAttack(loc, boost)) {
                            rc.setIndicatorString("Boost: " + boost);
                            rc.attack(loc, boost);
                            return true;
                        }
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

}
