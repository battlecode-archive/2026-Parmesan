package smartmicro.Utils;

import battlecode.common.*;
import smartmicro.Roles.Miner;
import smartmicro.Roles.Rush;
import smartmicro.Utils.AdditionalClasses.Thrown;

import java.util.ArrayList;

import static java.lang.Math.min;


public class Attack extends Globals {
    static int holdingRounds = 0;
    static int roundsBeingHeld = 0;
    public static boolean canPickUp(MapLocation pos, RobotInfo enemy){
        if(!rc.isActionReady()) return false;
        if(rc.getCarrying()!=null) return false;
        int d = pos.distanceSquaredTo(enemy.location);
        if(d>2) return false;
        if(rc.getHealth()>enemy.health) return true;
        Direction d1 = enemy.location.directionTo(pos);
        Direction d2 = enemy.direction;
        return d1.dx*d2.dx+d1.dy*d2.dy <= 0;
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
    public static final int[] cheeseToUse = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 2, 0, 0
            , 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 0, 0, 0, 0, 1, 2,
            2, 2, 2, 2, 2, 2, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
            , 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2};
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
    public static boolean scratch() throws GameActionException {
        if(!rc.isActionReady()) return false;
        RobotInfo target = null;
        for(int i = 0; i<enemyRobots.length; i++){
            if(rc.canAttack(enemyRobots[i].location) && (target == null || target.health<enemyRobots[i].health)){
                target = enemyRobots[i];
            }
        }
        if(target==null) return false;
        if (target.health <= 13){
            //TODO: ANSON CHECK THIS (TRY TO 1 SHOT THEM)
            if (rc.canAttack(target.location, cheeseToUse[target.health])) {
                rc.attack(target.location, cheeseToUse[target.health]);
                enemyRobots = rc.senseNearbyRobots(-1,opponentTeam);
                target = null;
                for(RobotInfo info: enemyRobots){
                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                    else if(target==null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(target.location) || (info.health<target.health &&rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(target.location))){
                        target = info;
                    }
                }
            } else
                rc.attack(target.location);
        } else if (target.health>rc.getHealth() && target.health-rc.getHealth()<=13){
            if(rc.canAttack(target.location,min(2,damageToCheese(target.health-rc.getHealth()))))
                rc.attack(target.location,min(2,damageToCheese(target.health-rc.getHealth())));
            else
                rc.attack(target.location);
        }else{
            if(rc.canAttack(target.location,2))
                rc.attack(target.location,2);
            else
                rc.attack(target.location);
        }
        return true;
    }
    public static boolean canUseTrap () {
        return (rc.getRawCheese() >= 20 || (rc.getGlobalCheese() >= useTrapCheeseThreshold - rc.getRawCheese() * globalCheeseTrapSubstitute && rc.getCurrentRatCost()>50)) && enemyRobots.length>=2;
    }
    public static void trapMicro () throws GameActionException {
        if (!canUseTrap() || newestSqueaks.length >= enemyRobots.length + 1) return;
        // ok we are in danger, we want to place traps
        // (don't waste traps) only place adjacent to enemy
        MapLocation bestTrap = null;
        int score = 0;
        for (Direction dir:directions) if (rc.canPlaceRatTrap(rc.getLocation().add(dir))) {
            MapLocation cand = rc.getLocation().add(dir);
            int sscore = 0;
            for (Direction dir2:directions) if (rc.canSenseRobotAtLocation(cand.add(dir2))) {
                RobotInfo poss = rc.senseRobotAtLocation(cand.add(dir2));
                if (poss.getTeam() == opponentTeam) {
                    if (poss.getHealth() > 50) sscore += 3;
                    else sscore += 2;
                }
            }
            if (sscore > score) {
                score = sscore;
                bestTrap = cand;
            }
        }
        if (bestTrap != null && rc.canPlaceRatTrap(bestTrap)) rc.placeRatTrap(bestTrap);
    }
    public static void gunner() throws GameActionException{
        holdingRounds++;
        ArrayList<Direction> safeDirs = getSafeDirections();
        if(rc.getCarrying()==null){
            holdingRounds=0;
            return;
        }
        rc.setIndicatorString("gunner");
        if(rc.canThrowRat() && closestEnemyKing!=null){
            if(rc.getLocation().distanceSquaredTo(closestEnemyKing)<=15){
                if(rc.canTurn() || rc.getLocation().directionTo(closestEnemyKing) == rc.getDirection()) {
                    Vision.turn(rc.getLocation().directionTo(closestEnemyKing));
                    if (rc.canThrowRat()) rc.throwRat();
                }
            }
        }
        if(!rc.isActionReady() && closestEnemy != null) {
            for(int i = 0; i<safeDirs.size(); i++){
                if(safeDirs.get(i) ==Direction.CENTER)
                    break;
                if(rc.canMove(safeDirs.get(i))){
                    rc.move(safeDirs.get(i));
                    break;
                }
            }
            return;
        }
        rc.setIndicatorString("can shoot");
        //TODO move to frontline/ move in to throw
        if(closestEnemy!=null){
            for(int i = 0; i<8; i++){
                MapLocation x = closestEnemy.location.add(adjacentDirections[i]).add(adjacentDirections[i]);
                if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn(rc.getLocation().directionTo(closestEnemy.location))||rc.getLocation().add(rc.getLocation().directionTo(x)).directionTo(closestEnemy.location)==rc.getDirection())){
                    Direction dir = rc.getLocation().directionTo(x);
                    MapLocation loc = rc.getLocation().add(dir);
                    if (rc.canMove(dir) || dir == Direction.CENTER) {
                        if(dir!=Direction.CENTER)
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
        for(int j = 0; j<8; j++) {
            MapLocation x = rc.getLocation().add(adjacentDirections[j]).add(adjacentDirections[j]);
            if ((Vision.hasSeenLocation(x) && (Vision.isWall(x) || Vision.isDirt(x))) || (!rc.onTheMap(x) && rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
                Vision.turn(adjacentDirections[j]);
                if (rc.canThrowRat()) {
                    rc.throwRat();
                    holdingRounds = 0;
                    return;
                }
            }
        }
        if(holdingRounds==8 || (!rc.isMovementReady() && !safeDirs.contains(Direction.CENTER))){
            //desperateThrow();
            Direction d = newBestThrowingDirection(rc.getCarrying());
            if(d!=null && rc.canTurn(d))
                Vision.turn(d);
            if(rc.canThrowRat())
                rc.throwRat();
            holdingRounds = 0;
        }
    }
    public static ArrayList<Direction> getSafeDirections () throws GameActionException {
        ArrayList<Direction> safeDirections = new ArrayList<>();
        for (Direction attempt: Direction.DIRECTION_ORDER) {
            boolean safe = true;
            MapLocation loc = rc.getLocation().add(attempt);
            if((!rc.canMove(attempt) && !rc.canRemoveDirt(loc)) && !attempt.equals(Direction.CENTER))
                continue;
            boolean multiple = false;
            for (Thrown uhoh: alliesThrown) {
                if (!uhoh.isSafe(loc)) {
                    safe = false;
                    break;
                }
            }
            if (!safe) continue;
            for (RobotInfo enemy: enemyRobots) {
                int dist = loc.distanceSquaredTo(enemy.location);
                if (dist > 8 || enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
                if(!Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
                    continue;
                if (dist <= 2) {
                    if (enemy.carryingRobot != null) {
                        if (rc.isActionReady() && (rc.getHealth() > enemy.health || !isWithinVision(enemy.location, enemy.direction, loc, enemy.type.visionConeRadiusSquared))) {
                            if (multiple) {
                                safe = false;
                                break;
                            }
                            multiple = true;
                            continue;
                        }
                        safe = false;
                        break;
                    }
                    if (enemy.health <= 12) {
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                        continue;
                    }
                    if (dist == 2) {
                        if (multiple) {
                            safe = false;
                            break;
                        }
                        multiple = true;
                    } else if (dist == 1) {
                        MapLocation left = loc.add(loc.directionTo(enemy.location).rotateLeft().rotateLeft());
                        MapLocation right = loc.add(loc.directionTo(enemy.location).rotateRight().rotateRight());
                        if ((Vision.hasSeenLocation(left) && !Vision.isPassableWithDig(left)) && (Vision.hasSeenLocation(right) && !Vision.isPassableWithDig(right))) {
                            if (multiple) {
                                safe = false;
                                break;
                            }
                            multiple = true;
                        } else {
                            safe = false;
                            break;
                        }
                    }
                } else {
                    if (dist != 5 && enemy.carryingRobot != null) {
                        safe = false;
                        break;
                    }
                    if (enemy.health > rc.getHealth()) {
                        safe = false;
                        break;
                    }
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
    public static boolean retreat() throws GameActionException {

        if(rc.canCarryRat(closestEnemy.location)) {
            rc.carryRat(closestEnemy.location);
            enemyRobots = rc.senseNearbyRobots(-1,opponentTeam);
            closestEnemy = null;
            for(RobotInfo info: enemyRobots){
                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                else if(closestEnemy==null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health<closestEnemy.health &&rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))){
                    closestEnemy = info;
                }
            }
            if(closestEnemy==null) return false;
        }
        trapMicro();
        scratch();
        int minDis = 1000;
        Direction bestDir = Direction.CENTER;
        for(int i = 0; i<8; i++) {
            if(!rc.canMove(adjacentDirections[i]))continue;
            int minD = 1000;
            for (RobotInfo enemy : enemyRobots) {
                minD = min(minD,rc.getLocation().add(adjacentDirections[i]).distanceSquaredTo(enemy.location));
            }
            if(minD<minDis){
                minDis = minD;
                bestDir = adjacentDirections[i];
            }
        }
        if(bestDir!=Direction.CENTER && rc.canMove(bestDir))rc.move(bestDir);
        scratch();
        return true;
    }
    public static boolean moveIn() throws GameActionException {
        ArrayList<Direction> invisDirections = getInvisDirections();
        RobotInfo helping = null;
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.location.distanceSquaredTo(closestEnemy.location)<=rc.getLocation().distanceSquaredTo(closestEnemy.location) || (helping!=null && ally.location.distanceSquaredTo(closestEnemy.location)<=helping.location.distanceSquaredTo(closestEnemy.location))){
                helping = ally;
            }
        }
        //attempt kidnap
        if(rc.canCarryRat(closestEnemy.location)) {
            rc.carryRat(closestEnemy.location);
            enemyRobots = rc.senseNearbyRobots(-1,opponentTeam);
            closestEnemy = null;
            for(RobotInfo info: enemyRobots){
                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                else if(closestEnemy==null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health<closestEnemy.health &&rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))){
                    closestEnemy = info;
                }
            }
            if(closestEnemy==null) return false;
        }
        for(RobotInfo enemy: enemyRobots) {
            if(enemy.location.distanceSquaredTo(rc.getLocation())>=9)continue;
            for(Direction dir: invisDirections){
                if(canPickUp(rc.getLocation().add(dir),enemy)) {
                    //rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                    if (isWithinVision(rc.getLocation().add(dir), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                    } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(dir), dir, enemy.location, enemy.getType().visionConeRadiusSquared)) {
                        Vision.turn(dir);
                    }
                    if (rc.canMove(dir)) {
                        if (dir != Direction.CENTER)
                            rc.move(dir);
                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                            closestEnemy = null;
                            for (RobotInfo info : enemyRobots) {
                                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                    closestEnemy = info;
                                }
                            }
                            if (closestEnemy == null) return false;
                        } else if (canPickUp(rc.getLocation(), enemy) && rc.canTurn(rc.getLocation().directionTo(enemy.location))) {
                            Vision.turn(rc.getLocation().directionTo(enemy.location));
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                    else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                        closestEnemy = info;
                                    }
                                }
                            }
                            if (closestEnemy == null) return false;
                        }
                    }
                    if (rc.getCarrying() == null)
                        System.out.println("CARRYING NULL");
                }
            }
        }
        for(RobotInfo enemy: enemyRobots) {
            if(enemy.location.distanceSquaredTo(rc.getLocation())>=9)continue;
            for(Direction dir: Direction.allDirections()){
                if(canPickUp(rc.getLocation().add(dir),enemy)) {
                    //rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                    if (isWithinVision(rc.getLocation().add(dir), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                    } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(dir), dir, enemy.location, enemy.getType().visionConeRadiusSquared)) {
                        Vision.turn(dir);
                    }
                    if (rc.canMove(dir)) {
                        if (dir != Direction.CENTER)
                            rc.move(dir);
                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                            closestEnemy = null;
                            for (RobotInfo info : enemyRobots) {
                                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                    closestEnemy = info;
                                }
                            }
                            if (closestEnemy == null) return false;
                        } else if (canPickUp(rc.getLocation(), enemy) && rc.canTurn(rc.getLocation().directionTo(enemy.location))) {
                            Vision.turn(rc.getLocation().directionTo(enemy.location));
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                    else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                        closestEnemy = info;
                                    }
                                }
                                if (closestEnemy == null) return false;
                            }
                        }
                    }
                    if (rc.getCarrying() == null)
                        System.out.println("CARRYING NULL");
                }
            }
        }
        if(closestEnemy==null) return false;
        scratch();
        if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))){
            if(invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location))) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateLeft())) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            } else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateRight())){
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight())) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft())) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            }
        }else if(rc.getLocation().distanceSquaredTo(closestEnemy.location)>15)
            BugNavigator.moveTo(closestEnemy.location,true);

        //if (canUseTrap()) trapMicro();
        scratch();
        if (rc.isMovementReady()) {
            for (Direction dir : invisDirections) {
                if (rc.canMove(dir) && dir!=Direction.CENTER && 15>=rc.getLocation().add(dir).distanceSquaredTo(closestEnemy.location)) {
                    scratch();
                    rc.move(dir);
                    scratch();
                    break;
                }
            }
        }
        scratch();
        if(rc.isMovementReady()&&rc.getHealth()<closestEnemy.health && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8){
            if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()))){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
                scratch();
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft())){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft());
                scratch();
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateRight())){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateRight());
                scratch();
                if(closestEnemy==null) return false;
            }
        }
        if(closestEnemy==null) return false;
        if(rc.canTurn(rc.getLocation().directionTo(closestEnemy.location)))
            Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
        scratch();

        return true;
    }
    public static boolean holdLine() throws GameActionException {
        ArrayList<Direction> safeDirections = getSafeDirections();
        ArrayList<Direction> invisDirections = getInvisDirections();
        RobotInfo helping = null;
        for(RobotInfo ally: rc.senseNearbyRobots(-1,rc.getTeam())){
            if(ally.location.distanceSquaredTo(closestEnemy.location)<=rc.getLocation().distanceSquaredTo(closestEnemy.location) || (helping!=null && ally.location.distanceSquaredTo(closestEnemy.location)<=helping.location.distanceSquaredTo(closestEnemy.location))){
                helping = ally;
            }
        }
        //attempt kidnap
        if(rc.canCarryRat(closestEnemy.location)) {
            rc.carryRat(closestEnemy.location);
            enemyRobots = rc.senseNearbyRobots(-1,opponentTeam);
            closestEnemy = null;
            for(RobotInfo info: enemyRobots){
                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                else if(closestEnemy==null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health<closestEnemy.health &&rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))){
                    closestEnemy = info;
                }
            }
            if(closestEnemy==null) return false;
        }
        for(RobotInfo enemy: enemyRobots) {
            if(enemy.location.distanceSquaredTo(rc.getLocation())>=9)continue;
            for(Direction dir: invisDirections){
                if(canPickUp(rc.getLocation().add(dir),enemy)) {
                    //rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                    if (isWithinVision(rc.getLocation().add(dir), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                    } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(dir), dir, enemy.location, enemy.getType().visionConeRadiusSquared)) {
                        Vision.turn(dir);
                    }
                    if (rc.canMove(dir)) {
                        if (dir != Direction.CENTER)
                            rc.move(dir);
                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                            closestEnemy = null;
                            for (RobotInfo info : enemyRobots) {
                                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                    closestEnemy = info;
                                }
                            }
                            if (closestEnemy == null) return false;
                        } else if (canPickUp(rc.getLocation(), enemy) && rc.canTurn(rc.getLocation().directionTo(enemy.location))) {
                            Vision.turn(rc.getLocation().directionTo(enemy.location));
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                    else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                        closestEnemy = info;
                                    }
                                }
                            }
                            if (closestEnemy == null) return false;
                        }
                    }
                    if (rc.getCarrying() == null)
                        System.out.println("CARRYING NULL");
                }
            }
        }
        for(RobotInfo enemy: enemyRobots) {
            if(enemy.location.distanceSquaredTo(rc.getLocation())>=9)continue;
            for(Direction dir: safeDirections){
                if(canPickUp(rc.getLocation().add(dir),enemy)) {
                    //rc.setIndicatorDot(rc.getLocation().add(dir),255,255,255);
                    if (isWithinVision(rc.getLocation().add(dir), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                    } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(dir), dir, enemy.location, enemy.getType().visionConeRadiusSquared)) {
                        Vision.turn(dir);
                    }
                    if (rc.canMove(dir)) {
                        if (dir != Direction.CENTER)
                            rc.move(dir);
                        if (rc.canCarryRat(enemy.location)) {
                            rc.carryRat(enemy.location);
                            enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                            closestEnemy = null;
                            for (RobotInfo info : enemyRobots) {
                                if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                    closestEnemy = info;
                                }
                            }
                            if (closestEnemy == null) return false;
                        } else if (canPickUp(rc.getLocation(), enemy) && rc.canTurn(rc.getLocation().directionTo(enemy.location))) {
                            Vision.turn(rc.getLocation().directionTo(enemy.location));
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location)) continue;
                                    else if (closestEnemy == null || rc.getLocation().distanceSquaredTo(info.location) < rc.getLocation().distanceSquaredTo(closestEnemy.location) || (info.health < closestEnemy.health && rc.getLocation().distanceSquaredTo(info.location) <= rc.getLocation().distanceSquaredTo(closestEnemy.location))) {
                                        closestEnemy = info;
                                    }
                                }
                                if (closestEnemy == null) return false;
                            }
                        }
                    }
                    if (rc.getCarrying() == null)
                        System.out.println("CARRYING NULL");
                }
            }
        }
        if(closestEnemy==null) return false;
        if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))){
            if(invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location))) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateLeft())) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            } else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && invisDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateRight())){
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }else if(safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location)) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && safeDirections.contains(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            }
        }else if(rc.getLocation().distanceSquaredTo(closestEnemy.location)>15)
            BugNavigator.moveTo(closestEnemy.location,true);

        if (canUseTrap()) trapMicro();

        if (rc.isMovementReady()) {
            for (Direction dir : invisDirections) {
                if (rc.canMove(dir) && dir!=Direction.CENTER && 15>=rc.getLocation().add(dir).distanceSquaredTo(closestEnemy.location)) {
                    scratch();
                    rc.move(dir);
                    scratch();
                    break;
                }
            }
        }
        if (rc.isMovementReady()) {
            for (Direction dir : safeDirections) {
                if (rc.canMove(dir)) {
                    if(!canUseTrap()){
                        scratch();
                    }
                    if(dir==Direction.CENTER)
                        break;
                    rc.move(dir);
                    scratch();
                    break;
                }
            }
        }
        if(rc.isMovementReady()&&rc.getHealth()<closestEnemy.health && rc.getLocation().distanceSquaredTo(closestEnemy.location)<=8){
            if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()))){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()));
                scratch();
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft())){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateLeft());
                scratch();
            } else if(rc.canMove(closestEnemy.location.directionTo(rc.getLocation()).rotateRight())){
                if(!canUseTrap()){
                    scratch();
                    if(closestEnemy==null) return false;
                }
                rc.move(closestEnemy.location.directionTo(rc.getLocation()).rotateRight());
                scratch();
                if(closestEnemy==null) return false;
            }
        }
        if(closestEnemy==null) return false;
        if(rc.canTurn(rc.getLocation().directionTo(closestEnemy.location)))
            Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
        scratch();
        return true;
    }
    public static boolean attack() throws GameActionException {
        if(closestEnemy==null) {
            if(catRobots.length>0){
                catMicro();
            }
            return false;
        }
        if(rc.getCarrying()!=null) {
            if (rc.getCarrying().getTeam().equals(myTeam)) return false;
            gunner();
        }
        if(closestEnemy.health-rc.getHealth()>13 || squeaksReadLastRound+2<enemyRobots.length){
            holdLine();
        }else if(squeaksReadLastRound>enemyRobots.length){
            holdLine();
        }else{
            holdLine();
        }
        /*








         */
        return true;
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
    public static boolean attackKing() throws GameActionException {
        return attackType(UnitType.RAT_KING);
    }
    public static boolean attackBaby() throws GameActionException {
        return attackType(UnitType.BABY_RAT);
    }
    public static boolean attackCat() throws GameActionException {
        return attackType(UnitType.CAT);
    }

}
