package squeaky.Utils;

import battlecode.common.*;
import squeaky.Roles.Rush;

import static java.lang.Math.min;


public class Attack extends Globals {
    static Direction lock = null;
    static int holdingRounds = 0;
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

    public static void holdingRat() throws GameActionException {

    }
    public static void lockIn() throws GameActionException {
        if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8)
            lock = null;
        if(lock==null)
            return;

        if (rc.canTurn(lock)) Vision.turn(lock);
        if(rc.canMove(lock))
            rc.move(lock);

        // TODO: ANSON IS THIS FINE?
        if (rc.senseNearbyRobots(-1, opponentTeam).length == 0)
            lock = null;
    }
    public static void prioritizeKing() throws GameActionException{
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.health<20 && rc.canCarryRat(ally.location)){
                Direction d = newBestThrowingDirection(ally);
                if(d!=null) {
                    rc.carryRat(ally.location);
                    if (rc.canThrowRat() && rc.canTurn() || rc.getDirection() == d) {
                        Vision.turn(d);
                        if(rc.canThrowRat()) {
                            lock = rc.getDirection();
                            rc.throwRat();
                        }
                    }
                }
            }
        }

        if(closestEnemyKing==null)
            return;
        for(Direction dir: Direction.cardinalDirections()){
            MapLocation adj = closestEnemyKing.location.add(dir).add(dir);
            if(rc.canPlaceRatTrap(adj)){
                rc.placeRatTrap(adj);
            }
        }
        if(rc.canAttack(closestEnemyKing.location)){
            rc.attack(closestEnemyKing.location);
        }
        for(Direction dir: Direction.allDirections()){
            if(rc.canAttack(closestEnemyKing.location.add(dir)))
                rc.attack(closestEnemyKing.location.add(dir));
        }
        if(rc.canMove(rc.getLocation().directionTo(closestEnemyKing.location))){
            rc.move(rc.getLocation().directionTo(closestEnemyKing.location));
        }else if(rc.canMove(rc.getLocation().directionTo(closestEnemyKing.location).rotateLeft())) {
            rc.move(rc.getLocation().directionTo(closestEnemyKing.location).rotateLeft());
        }else if(rc.canMove(rc.getLocation().directionTo(closestEnemyKing.location).rotateRight())) {
            rc.move(rc.getLocation().directionTo(closestEnemyKing.location).rotateRight());
        }
    }

    public static boolean attemptKidnap() throws GameActionException{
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
                    gunner();
                    return true;
                }

                // Can't pick up
                // Move diagonally so enemy can't see → rotate → pick up → throw
                for (Direction d1 : Direction.allDirections()) {
                    if(d1.dx ==0 ||d1.dy == 0) continue;

                    if (!rc.canMove(d1)) continue;

                    // enemy cannot see next tile
                    if (canPickUp(rc.getLocation().add(d1),enemy) && willGetKidnapped(rc.getLocation().add(d1),enemy.ID)<=1) {
                        rc.setIndicatorString("KIDNAP");
                        rc.move(d1);

                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            gunner();
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean retreat () throws GameActionException {
        if (newestSqueaks.length < enemyRobots.length) {

            rc.setIndicatorString("RETREAT");

            dontTurn();
            if (rc.canMove(closestEnemy.location.directionTo(rc.getLocation()))) {
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
                Vision.lookAround();
            }

            return true;
        }
        return false;
    }

    // return true if actually attacked
    public static boolean attack () throws GameActionException {

        //if (retreat()) return;

        if(rc.getCarrying()!=null){
            gunner();
        }
        if(attemptKidnap()){
            //can move
            return true;
        }
        prioritizeKing();
        lockIn();
        if (enemyRobots.length == 0) return false;
        // Look through enemy robots
        Attack.attackType(UnitType.BABY_RAT);
        int best = -1000;
        Direction todo = null;
        for (Direction dir:directions) {
            if (!rc.canMove(dir)) continue;
            int score = 0;
            MapLocation next = rc.getLocation().add(dir);
            boolean bruh = willGetKidnapped(next, 0) > 0;
            int d1 = 0, d2 = 0, d3 = 0;
            for (RobotInfo enemy:enemyRobots) {
                int dist = next.distanceSquaredTo(enemy.getLocation());
                if (dist <= 8) d1 ++;
                else if (dist <= 15) d2 ++;
                else d3 ++;
            }
            if (rc.isActionReady()) {
                if (d1 == 1) score += 5;
                else score += d1 * 3;
                if (bruh) score += d2 * -2;
                else if (d2 >= 2) score += 2*d2;
                else score += 2;
                score += d3 * 2;
            } else {
                if (bruh && d1 > 1) score += -d1 * 4;
                else score += d1 * -3;
                if (bruh) score += d2 * -2;
                else if (d2 >= 2) score += d2;
                else score += 3;
                score += d3 * 2;
            }
            if (score > best) {
                best = score;
                todo = dir;
            }
        }

        if (best == -1000) return false;
        if (rc.canMove(todo)) rc.move(todo);
        if (attemptKidnap()) {
            return true;
        }
        Attack.attackType(UnitType.BABY_RAT);
        return true;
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
                }else
                    return 0;
            }
        }
        return 0;
    }

    public static void desperateThrow() throws GameActionException{

    }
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
                rc.turn(d);
            if(rc.canThrowRat())
                rc.throwRat();
            holdingRounds = 0;
            return;
        }
        if (rc.isActionReady() && !rc.canThrowRat()) {
            MapLocation poss = rc.getLocation().add(rc.getDirection());
            if (rc.onTheMap(poss)) {
                if (rc.canSenseRobotAtLocation(poss)) {
                    RobotInfo bruh = rc.senseRobotAtLocation(poss);
                    if (bruh.getTeam() == opponentTeam) {
                        // step back and yeet
                        if (rc.canMove(rc.getDirection().opposite())) {
                            rc.move(rc.getDirection().opposite());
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
        if(!rc.canThrowRat()) {
            if(closestEnemy!=null && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8 && rc.canMove(closestEnemy.location.directionTo(rc.getLocation()))){
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
            }
            return;
        }
        rc.setIndicatorString("can shoot");
        //TODO move to frontline/ move in to throw
        if(closestEnemy!=null){
            for(int i = 0; i<8; i++){
                MapLocation x = closestEnemy.location.add(adjacentDirections[i]).add(adjacentDirections[i]);
                if(x.isAdjacentTo(rc.getLocation()) && rc.canMove(rc.getLocation().directionTo(x)) && rc.canTurn(rc.getLocation().directionTo(closestEnemy.location))){
                    rc.move(rc.getLocation().directionTo(x));
                    rc.turn(rc.getLocation().directionTo(closestEnemy.location));
                    if(rc.canThrowRat()) {
                        rc.throwRat();
                        holdingRounds = 0;
                        return;
                    }
                }
            }
        }
    }

    public static int willGetKidnapped(MapLocation loc, int ignoreID) throws GameActionException{
        int no = 0;
        for(int i = 0; i<adjacentDirections.length; i++){
            if(rc.canSenseLocation(loc.add(adjacentDirections[i])) && !rc.sensePassability(loc.add(adjacentDirections[i])))
                continue;
            for(int j = 0; j<enemyRobots.length; j++){
                if(enemyRobots[j].getID()==ignoreID)
                    continue;
                if(enemyRobots[j].location.isAdjacentTo(loc.add(adjacentDirections[i])))
                    no++;
                if(enemyRobots[j].location.equals(loc.add(adjacentDirections[i])))
                    no+=2;
            }
        }
        return no;
    }

    public static void newAttack() throws GameActionException{
        if(rc.getCarrying()!=null)
            gunner();
        int noAllies = newestSqueaks.length;
        int noEnemies = enemyRobots.length;
        if(closestEnemy==null)
            return;
        for(int i = 0; i<8; i++){
            if(!rc.canMove(adjacentDirections[i]))
                continue;
            if(canPickUp(rc.getLocation().add(adjacentDirections[i]),closestEnemy)){
                if(noAllies>noEnemies){
                    if(willGetKidnapped(rc.getLocation().add(adjacentDirections[i]),closestEnemy.getID())<=3){
                        rc.move(adjacentDirections[i]);
                        if(rc.canTurn(rc.getLocation().directionTo(closestEnemy.location)))
                            rc.turn(rc.getLocation().directionTo(closestEnemy.location));
                        if(rc.canCarryRat(closestEnemy.location)) {
                            rc.carryRat(closestEnemy.location);
                            gunner();
                            return;
                        }
                    }
                }else{
                    if(willGetKidnapped(rc.getLocation().add(adjacentDirections[i]),closestEnemy.getID())==0){
                        rc.move(adjacentDirections[i]);
                        if(rc.canTurn(rc.getLocation().directionTo(closestEnemy.location)))
                            rc.turn(rc.getLocation().directionTo(closestEnemy.location));
                        if(rc.canCarryRat(closestEnemy.location)) {
                            rc.carryRat(closestEnemy.location);
                            gunner();
                            return;
                        }
                    }
                }
            }else if(noAllies>noEnemies && willGetKidnapped(rc.getLocation().add(adjacentDirections[i]),closestEnemy.getID())==1){
                rc.move(adjacentDirections[i]);
            }
        }
        if(rc.canAttack(closestEnemy.location))
            rc.attack(closestEnemy.location);
        if(willGetKidnapped(rc.getLocation(),-1)>0){
            if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation())))
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
        }
        if(rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8)
            dontMove();

        if(rc.canTurn()) {
            rc.turn(rc.getLocation().directionTo(closestEnemy.location));
        }

    }

    public static Boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        if (type.equals(UnitType.CAT)) {
            for (RobotInfo nearbyRobot : nearbyRobots) if (nearbyRobot.getType() == UnitType.CAT) {
                MapLocation cat = nearbyRobot.getLocation();
                MapLocation m1 = new MapLocation(cat.x, cat.y);
                MapLocation m2 = new MapLocation(cat.x + 1, cat.y);
                MapLocation m3 = new MapLocation(cat.x, cat.y + 1);
                MapLocation m4 = new MapLocation(cat.x + 1, cat.y + 1);
                if (rc.canAttack(m1)) rc.attack(m1);
                if (rc.canAttack(m2)) rc.attack(m2);
                if (rc.canAttack(m3)) rc.attack(m3);
                if (rc.canAttack(m4)) rc.attack(m4);
            }
        } else {
            for (RobotInfo nearbyRobot : enemyRobots) {
                if (nearbyRobot.getType() == type) {
                    // attack if can
                    int boost = 0;
                    if (type == UnitType.RAT_KING) {
                        boost = 0;
                    } else {
                        if (nearbyRobot.getHealth() == 11) boost = 1;
                        else if (nearbyRobot.getHealth() == 12) boost = 2;
                    }
                    if (rc.getRawCheese() == 0 && rc.getGlobalCheese() < safeCheeseReserve/2) boost = 0;
                    for (MapLocation loc : getRobotLocations(nearbyRobot.getLocation(), type)) {
                        if (rc.canAttack(loc, boost)) {
                            if (boost > 0) {
                                rc.setIndicatorDot(rc.getLocation(), 255, 255, 0);
                                System.out.println("Boosted attack!");
                            }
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
