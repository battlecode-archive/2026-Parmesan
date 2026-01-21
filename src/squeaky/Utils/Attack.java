package squeaky.Utils;

import battlecode.common.*;
import squeaky.Roles.Rush;

import java.util.ArrayList;

import static java.lang.Math.min;


public class Attack extends Globals {
    static int holdingRounds = 0;
    static int roundsBeingHeld = 0;
    public static final int[] cheeseToUse = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 2, 0, 0
            , 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 0, 0, 0, 0, 1, 2,
            2, 2, 2, 2, 2, 2, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
            , 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2};

    public static ArrayList<Direction> getSafeDirections () throws GameActionException {
        ArrayList<Direction> safeDirections = new ArrayList<>();
        for (Direction attempt: Direction.DIRECTION_ORDER) {
            boolean safe = true;
            MapLocation loc = rc.getLocation().add(attempt);
            if(!rc.canMove(attempt) && !rc.canRemoveDirt(loc) && attempt!=Direction.CENTER)
                continue;
            boolean multiple = false;
            for (RobotInfo enemy: enemyRobots) {
                if (enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
                if(!Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
                    continue;
                if(enemy.location.distanceSquaredTo(loc)==2) {
                    if (multiple) {
                        safe = false;
                        break;
                    }
                    multiple = true;
                } else if (enemy.location.distanceSquaredTo(loc) <= 2) {
                    MapLocation left = loc.add(loc.directionTo(enemy.location).rotateLeft().rotateLeft());
                    MapLocation right = loc.add(loc.directionTo(enemy.location).rotateRight().rotateRight());
                    if ((Vision.hasSeenLocation(left) && !Vision.isPassableWithDig(left)) && (Vision.hasSeenLocation(right) && !Vision.isPassableWithDig(right))) {
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                    } else {
                        if (loc.distanceSquaredTo(enemy.location) == 1) {
                            safe = false;
                            break;
                        } else if (rc.getHealth() + (rc.isActionReady() ? cheeseToUse[enemy.health] : 0) < enemy.health) {
                            safe = false;
                            break;
                        }
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                    }
                } else if (enemy.location.distanceSquaredTo(loc) <= 8) {
                    if (multiple) {
                        safe = false;
                        break;
                    } else {
                        multiple = true;
                    }
                }
            }
            if (safe) {
                safeDirections.add(attempt);
                rc.setIndicatorDot(loc, 0, 0, 0);
            }
        }
        return safeDirections;
    }

    public static ArrayList<Direction> getInvisDirections () throws GameActionException {
        ArrayList<Direction> safeDirections = new ArrayList<>();
        for (Direction attempt: Direction.DIRECTION_ORDER) {
            boolean invis = true;
            MapLocation loc = rc.getLocation().add(attempt);
            if(!rc.canMove(attempt) && !rc.canRemoveDirt(loc))
                continue;
            for (RobotInfo enemy: enemyRobots) {
                if (enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
                if(!Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
                    continue;
                invis = false;
                break;
            }
            if (invis) {
                safeDirections.add(attempt);
                rc.setIndicatorDot(loc, 0, 0, 0);
            }
        }
        return safeDirections;
    }
    public static Boolean trapType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;
        if (rc.getRawCheese() < 5) return false;
        if (rc.getGlobalCheese() - 5 < trapGlobalCheeseThreshold) return false;

        // TS UNFINISHED /////////////////////////////////

        // find attackable robot of type
        for (RobotInfo nearbyRobot : enemyRobots) {
            if (nearbyRobot.getType().equals(type)) {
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
        if(!rc.isActionReady()) return false;
        if(rc.getCarrying()!=null) return false;
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return (d1.dx == d2.dx && d1.dy == -d2.dy && d1.dy != d2.dy) || (d1.dy == d2.dy && d1.dx == -d2.dx && d1.dx != -d2.dx) || (d1.dx != d2.dx && d1.dy != d2.dy);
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

    public static int damageToCheese(int dam){
        if(dam<=10)
            return 0;
        return (dam-11)*(dam-11)+1;
    }
    public static void catMicro() throws GameActionException {
        for(RobotInfo cat:catRobots){
            if(rc.isCooperation()) {
                Vision.turn(rc.getLocation().directionTo(cat.location));
                if (rc.canMoveForward())
                    rc.moveForward();
            }
            if(rc.canAttack(cat.location)){
                rc.attack(cat.location);
            }
        }

    }
    public static int steps(MapLocation start, MapLocation end) {
        return Math.max(Math.abs(start.x - end.x), Math.abs(start.y - end.y));
    }
    // return true if actually attacked
    public static boolean attack () throws GameActionException {
        if(rc.getCarrying()!=null)
            gunner();
        if(rc.isBeingCarried())
            roundsBeingHeld++;
        else
            roundsBeingHeld=0;
        if(roundsBeingHeld==2 && squeaksReadLastRound>=2 && rc.getHealth()<50)
            rc.disintegrate();

        if (rc.getRawCheese() >= minerReturnThreshold) return false;

        ArrayList<Direction> safeDirections = getSafeDirections();
        ArrayList<Direction> invisDirections = getInvisDirections();
        boolean attacked = false;
        if(closestEnemy==null) {
            if(catRobots.length>0){
                catMicro();
            }
            return false;
        }
        RobotInfo helping = null;
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.location.distanceSquaredTo(closestEnemy.location)<=rc.getLocation().distanceSquaredTo(closestEnemy.location) || (helping!=null && ally.location.distanceSquaredTo(closestEnemy.location)<=helping.location.distanceSquaredTo(closestEnemy.location))){
                helping = ally;
            }
        }
        //attempt kidnap
        if(rc.canCarryRat(closestEnemy.location)) {
            rc.carryRat(closestEnemy.location);
            gunner();
            attacked = true;
        }
        for(Direction dir: invisDirections){
            if(canPickUp(rc.getLocation().add(dir),closestEnemy)){
                rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                MapLocation remove = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(remove))
                    rc.removeDirt(remove);
                if(rc.canMove(dir)) {
                    if(dir!=Direction.CENTER)
                        rc.move(dir);
                    if (rc.canCarryRat(closestEnemy.location))
                        rc.carryRat(closestEnemy.location);
                    else if (canPickUp(rc.getLocation(),closestEnemy)&&rc.canTurn(rc.getLocation().directionTo(closestEnemy.location))) {
                        Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                        if(rc.canCarryRat(closestEnemy.location))
                            rc.carryRat(closestEnemy.location);
                        gunner();
                        attacked = true;
                    }
                }
            }
        }
        for(Direction dir: safeDirections){
            if(canPickUp(rc.getLocation().add(dir),closestEnemy)){
                rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                MapLocation remove = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(remove))
                    rc.removeDirt(remove);
                if(rc.canMove(dir)) {
                    if(dir!=Direction.CENTER)
                        rc.move(dir);
                    if (rc.canCarryRat(closestEnemy.location))
                        rc.carryRat(closestEnemy.location);
                    else if (canPickUp(rc.getLocation(),closestEnemy)&&rc.canTurn(rc.getLocation().directionTo(closestEnemy.location))) {
                        Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                        if(rc.canCarryRat(closestEnemy.location))
                            rc.carryRat(closestEnemy.location);
                        gunner();
                        attacked = true;
                    }
                }
            }
        }
        MapLocation remove = rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location));
        if (rc.canRemoveDirt(remove))
            rc.removeDirt(remove);
        if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))){
            if(invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location)))
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()))
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateRight()))
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            else if(safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location)) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)),closestEnemy.location)%2==0)
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()),closestEnemy.location)%2==0)
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()),closestEnemy.location)%2==0)
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
        }else if(rc.getLocation().distanceSquaredTo(closestEnemy.location)>15)
            BugNavigator.moveTo(closestEnemy.location,true);
        if(rc.canAttack(closestEnemy.location)){
            if(closestEnemy.health>rc.getHealth() && closestEnemy.health-rc.getHealth()<=13){
                if(rc.canAttack(closestEnemy.location,min(2,damageToCheese(closestEnemy.health-rc.getHealth()))))
                    rc.attack(closestEnemy.location,min(2,damageToCheese(closestEnemy.health-rc.getHealth())));
                else
                    rc.attack(closestEnemy.location);
            }else{
                if(rc.canAttack(closestEnemy.location,2))
                    rc.attack(closestEnemy.location,2);
                else
                    rc.attack(closestEnemy.location);
            }
            attacked = true;
        }
        if (rc.isMovementReady()) {
            for (Direction dir : invisDirections) {
                remove = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(remove))
                    rc.removeDirt(remove);
                if (rc.canMove(dir) && dir!=Direction.CENTER && rc.getLocation().distanceSquaredTo(closestEnemy.location)>=rc.getLocation().add(dir).distanceSquaredTo(closestEnemy.location)) {
                    rc.move(dir);
                    break;
                }
            }
        }
        if (rc.isMovementReady()) {
            for (Direction dir : safeDirections) {
                remove = rc.getLocation().add(dir);
                if (rc.canRemoveDirt(remove))
                    rc.removeDirt(remove);
                if (rc.canMove(dir)) {
                    if(dir==Direction.CENTER)
                        break;
                    rc.move(dir);
                    break;
                }
            }
        }
        /*if(rc.isMovementReady()&&rc.getHealth()<closestEnemy.health && rc.getLocation().isAdjacentTo(closestEnemy.location)){
            if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()))){
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft())){
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft());
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateRight())){
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateRight());
            }
        }*/
        if(rc.canTurn(rc.getLocation().directionTo(closestEnemy.location)))
            Vision.turn(rc.getLocation().directionTo(closestEnemy.location));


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
    public static int indexOf(Direction[] arr, Direction dir){
        for(int i = 0; i<arr.length; i++){
            if(arr[i]==dir)
                return i;
        }
        return -1;
    }

    public static boolean willGetKidnapped(MapLocation loc, Direction dir, int ignoreID) throws GameActionException{
        int[] arr = new int[8];
        for(int i = 0; i<adjacentDirections.length; i++){
            if(rc.canSenseLocation(loc.add(adjacentDirections[i])) && !rc.sensePassability(loc.add(adjacentDirections[i])))
                continue;
            for(int j = 0; j<enemyRobots.length; j++){
                if(enemyRobots[j].getID()==ignoreID)
                    continue;
                if(enemyRobots[j].location.isAdjacentTo(loc.add(adjacentDirections[i])) || enemyRobots[j].location.equals(loc.add(adjacentDirections[i]))) {
                    if(arr[i]==0)
                        arr[i]=1;
                    if(enemyRobots[j].health>rc.getHealth())
                        arr[i]=2;
                }
            }
        }
        if(dir != null) {
            int x = indexOf(adjacentDirections, dir);
            for(int i =0; i<arr.length; i++){
                if(arr[i]>=1 && (i-x+8)%8>1)
                    return true;
                if(arr[i]==2)
                    return true;
            }
        }
        for(int i =0; i<arr.length; i++){
            if(arr[(i+7)%8]>=1){
                for(int j = i+1; j<arr.length; j++){
                    if(arr[j]>=1)
                        return true;
                }
                break;
            }
        }
        return false;
    }


    public static boolean attackType(UnitType type) throws GameActionException {
        if (!rc.isActionReady()) return false;

        // find attackable robot of type
        if (type.equals(UnitType.CAT)) {
            for (RobotInfo nearbyRobot : catRobots) {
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
