package butternewmicro.Utils;

import butternewmicro.Utils.Globals;
import butternewmicro.Utils.Vision;
import butternewmicro.Roles.Rush;
import battlecode.common.*;

import static java.lang.Math.abs;
import static java.lang.Math.min;


public class Attack extends Globals {

    static Direction lock = null;
    public static boolean canPickUp(MapLocation pos, RobotInfo enemy){
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return (d1.dx == d2.dx && d1.dy == -d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);
    }


    public static Direction newBestThrowingDirection(RobotInfo enemy) throws GameActionException {
        Direction best = null;
        int score = 15;
        System.out.println("kidnapped");
        for(Direction dir: Direction.allDirections()){
            if(dir == Direction.CENTER)
                continue;
            MapLocation x = rc.getLocation();
            for(int i = 0; i<8; i++) {
                x = x.add(dir);
                if(!rc.onTheMap(x)){
                    if(i!=0 && score<=(28-i*4)){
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
                        if (i!=0 && score <= min(enemy.health,(28-i*4))) {
                            score = min(enemy.health,(28-i*4));
                            best = dir;
                        }
                    } else if (info.isDirt()) {
                        if (i!=0 && score <= min(enemy.health,(28-i*4))) {
                            score = min(enemy.health,(28-i*4));
                            best = dir;
                        }
                    }
                    break;
                }else if(rc.isLocationOccupied(x)){
                    RobotInfo bot = rc.senseRobotAtLocation(x);
                    if (i!=0 && bot.team == rc.getTeam() && score <= min(enemy.health,28-i*4) - min(bot.health,28-i*4)) {
                        score = min(enemy.health,28-i*4) - min(bot.health,28-i*4);
                        best = dir;
                    } else if (i!=0 && bot.team == rc.getTeam().opponent() && score <= min(enemy.health,28-i*4) + min(bot.health,28-i*4)) {
                        score = min(enemy.health,28-i*4) + min(bot.health,28-i*4);
                        best = dir;
                    }else if(i!=0 && bot.team==Team.NEUTRAL && score <= enemy.health) {
                        score = enemy.health;
                        best = dir;
                    }
                }
            }
        }
        if(best == null)
            System.out.println("gun");
        return best;

    }


    public static int throwDamage(MapLocation pos, Direction dir, RobotInfo enemy) throws GameActionException {
        MapLocation x = pos;
        for(int i = 0; i<8; i++) {
            x = x.add(dir);
            if(i!=0 && !rc.onTheMap(x)){
                return 46-i*4;
            }
            if (!rc.canSenseLocation(x))
                return 0;
            MapInfo info = rc.senseMapInfo(x);
            if (!info.isPassable()) {
                if (i!=0 && (info.isWall() || info.isDirt()))
                    return 46-i*4;
                return 0;
            }else if(rc.isLocationOccupied(x)){
                RobotInfo bot = rc.senseRobotAtLocation(x);
                if (i!=0 && bot.team == rc.getTeam()) {
                    return min(enemy.health,46-i*4) - min(bot.health,46-i*4);
                } else if (i!=0 && bot.team == rc.getTeam().opponent()) {
                    return min(enemy.health,46-i*4) + min(bot.health,46-i*4);
                }else if(i!=0 && bot.team==Team.NEUTRAL ) {
                    return enemy.health;
                }
            }
        }
        return 0;
    }

    public static void lockIn() throws GameActionException {
        if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8)
            lock = null;
        if(lock==null)
            return;

        if (rc.canTurn(lock)) Vision.turn(lock);
        if(rc.canMove(lock))
            rc.move(lock);

        if (rc.senseNearbyRobots(-1, opponentTeam).length == 0)
            lock = null;
    }

    public static boolean attemptKidnap(RobotController rc) throws GameActionException{
        for(RobotInfo enemy: rc.senseNearbyRobots(-1,rc.getTeam().opponent())){
            MapLocation myLoc = rc.getLocation();
            MapLocation eLoc = enemy.location;
            int d = myLoc.distanceSquaredTo(eLoc);

            if (d <= 8) {
                rc.setIndicatorString("kidnap?");
                // If can pick up
                if (rc.canCarryRat(enemy.location)) {
                    rc.carryRat(enemy.location);
                    Direction best = newBestThrowingDirection(enemy);
                    if(best==null)
                        return true;
                    if(rc.canTurn(best)){
                        Vision.turn(best);
                    }
                    if (rc.canThrowRat()) {
                        lock = rc.getDirection();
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
                        rc.setIndicatorString("KIDNAP");
                        rc.move(d1);

                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            Direction best = newBestThrowingDirection(enemy);
                            if(best==null)
                                return true;
                            if(rc.canTurn(best)){
                                Vision.turn(best);
                            }
                            if (rc.canThrowRat()) {
                                lock = rc.getDirection();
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

    public static boolean canGetKidnapped(MapLocation pos, Direction dir) throws GameActionException{
        for(int i = 0; i<nearbyRobots.length; i++){
            RobotInfo enemy = nearbyRobots[i];
            if(pos.distanceSquaredTo(enemy.location)>8)
                continue;
            if(enemy.health>rc.getHealth())
                return true;
            if(pos.distanceSquaredTo(enemy.location)==8 && isWithinVision(pos,dir,enemy.location,20))
                continue;
            if(dir!=rc.getLocation().directionTo(enemy.location))
                return true;
        }
        Threat[] CommsThreats = Comms.readThreats();
        for(int i = 0; i<CommsThreats.length; i++){
            Threat t = CommsThreats[i];
            if(pos.distanceSquaredTo(t.loc)>8)
                continue;
            if(pos.distanceSquaredTo(t.loc)==8 && isWithinVision(pos,dir,t.loc,20))
                continue;
            if(dir!=pos.directionTo(t.loc))
                return true;
        }
        return false;
    }

    public static int valuation(MapLocation pos, Direction dir) throws GameActionException{
        int score = 0;
        if(canGetKidnapped(pos,dir))
            score -= 100;
        if(canPickUp(pos,closestEnemy)&&!rc.canThrowRat()) {
            score += 200;
            score += throwDamage(pos,dir,closestEnemy);
        }
        if(rc.canThrowRat())
            score += throwDamage(pos,dir,rc.getCarrying());
        int denemy = pos.distanceSquaredTo(closestEnemy.location);
        score-=abs(denemy-8);
        if(closestAlly!=null) {
            int dally = pos.distanceSquaredTo(closestAlly.location);
            score -= abs(dally - 6);
        }
        if(Vision.isDangerous(pos))
            score -= 50;
        return score;
    }





    public static boolean attack(RobotController rc) throws GameActionException {
        if(closestEnemy==null)
            return false;
        for(int i = 0; i<enemyRobots.length; i++){
            RobotInfo enemy = enemyRobots[i];
            if(rc.canCarryRat(enemy.location))
                rc.carryRat(enemy.location);
        }
        int bestscore = -1000;
        Direction bestdir = null;
        Direction bestMove = null;
        for(Direction dir: Direction.allDirections()){
            if(dir==Direction.CENTER)
                continue;
            if(rc.canMove(dir)){
                int _score = valuation(rc.getLocation().add(dir),rc.getDirection());
                if(_score>bestscore){
                    bestscore = _score;
                    bestdir = rc.getDirection();
                    bestMove = dir;
                }
                if(rc.canTurn()){
                    _score = valuation(rc.getLocation().add(dir),Direction.NORTH);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.NORTH;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.NORTHEAST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.NORTHEAST;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.NORTHWEST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.NORTHWEST;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.EAST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.EAST;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.WEST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.WEST;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.SOUTH);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.SOUTH;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.SOUTHWEST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.SOUTHWEST;
                        bestMove = dir;
                    }
                    _score = valuation(rc.getLocation().add(dir),Direction.SOUTHEAST);
                    if(_score>bestscore){
                        bestscore = _score;
                        bestdir = Direction.SOUTHEAST;
                        bestMove = dir;
                    }
                }
            }
        }
        if(rc.canMove(bestMove)){
            rc.move(bestMove);
        }
        if(rc.canTurn(bestdir))
            Vision.turn(bestdir);
        for(int i = 0; i<enemyRobots.length; i++){
            RobotInfo enemy = enemyRobots[i];
            if(rc.canCarryRat(enemy.location))
                rc.carryRat(enemy.location);
        }
        if(rc.canThrowRat()) {
            Direction thr = newBestThrowingDirection(rc.getCarrying());
            if (thr != null && rc.canTurn(thr)) {
                Vision.turn(thr);
                rc.throwRat();
            }
        }
        if(rc.canPlaceRatTrap(closestEnemy.getLocation().add(closestEnemy.location.directionTo(rc.getLocation())))){
            rc.placeRatTrap(closestEnemy.getLocation().add(closestEnemy.location.directionTo(rc.getLocation())));
        }
        if(rc.canAttack(closestEnemy.location))
            rc.attack(closestEnemy.location);
        return true;
    }


    public static Boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        if (type.equals(UnitType.CAT)) {
            for (RobotInfo nearbyRobot : nearbyRobots) if (nearbyRobot.getType() == UnitType.CAT) {
                Direction dir = rc.getLocation().directionTo(nearbyRobot.getLocation());
                MapLocation attempt = rc.getLocation().add(dir);
                if (rc.canSenseRobotAtLocation(attempt) && rc.canAttack(attempt)) rc.attack(attempt);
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
