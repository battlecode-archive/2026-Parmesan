package squeaky.Utils;

import battlecode.common.*;
import squeaky.Roles.Miner;
import squeaky.Roles.Rush;
import squeaky.Utils.AdditionalClasses.Thrown;

import static java.lang.Math.min;


public class Attack extends Globals {
    static int holdingRounds = 0;
    public static final int[] cheeseToUse = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 2, 0, 0
            , 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 0, 0, 0, 0, 1, 2,
            2, 2, 2, 2, 2, 2, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
            , 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2};

    public static int getSafeDirections () throws GameActionException {
        int safeDirections = 0;
        for (int i = 0; i < 9; i++) {
            boolean safe = true;
            MapLocation loc = rc.getLocation().add(Direction.DIRECTION_ORDER[i]);
            if((!rc.canMove(Direction.DIRECTION_ORDER[i]) && !rc.canRemoveDirt(loc)) && i > 0)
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
                safeDirections += 1<<i;
                rc.setIndicatorDot(loc, 0, 0, 0);
            }
        }
        return safeDirections;
    }

    public static boolean canUseTrap () {
        return (rc.getRawCheese() >= 20 || (rc.getGlobalCheese() >= useTrapCheeseThreshold - rc.getRawCheese() * globalCheeseTrapSubstitute && rc.getCurrentRatCost()>50)) && enemyRobots.length>=2;
    }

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

    public static RobotInfo lastKnown = null;
    public static int lastRound = 0;

    public static boolean onevone () throws GameActionException {
        if(rc.getCarrying()!=null)
            gunner();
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
                if (rc.canTurn(dir)) Vision.turn(dir);
            } else {
                // either turn left or right
                Direction d = rc.getDirection();
                if (rc.canTurn()) {
                    if (rng.nextInt(2) == 0) Vision.turn(d.rotateRight().rotateRight());
                    else Vision.turn(d.rotateLeft().rotateLeft());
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
                if (!rc.canSenseRobot(enemy.ID)) Vision.turn(rc.getLocation().directionTo(enemy.getLocation()));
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
                        if (dirr != rc.getDirection()) Vision.turn(dirr);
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
            if (rc.canTurn()) Vision.turn(dir);
            if (rc.canMoveForward()) rc.moveForward();
        }

        // Turn to face the enemy
        if (rc.canTurn()) {
            Direction dir = rc.getLocation().directionTo(enemyLoc);
            if (dir != rc.getDirection() && dir != Direction.CENTER) Vision.turn(dir);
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

    public static int getInvisDirections () throws GameActionException {
        int safeDirections = 0;
        for (int i = 0; i < 9; i++) {
            boolean invis = true;
            MapLocation loc = rc.getLocation().add(Direction.DIRECTION_ORDER[i]);
            if(!rc.canMove(Direction.DIRECTION_ORDER[i]) && !rc.canRemoveDirt(loc))
                continue;
            for (RobotInfo enemy: enemyRobots) {
                if (enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
                if(!Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
                    continue;
                invis = false;
                break;
            }
            if (invis) {
                safeDirections += 1<<i;
                rc.setIndicatorDot(loc, 0, 0, 0);
            }
        }
        return safeDirections;
    }
    public static boolean trapType(UnitType type) throws GameActionException {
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
    public static boolean trapKing() throws GameActionException {
        return trapType(UnitType.RAT_KING);
    }
    public static boolean trapBaby() throws GameActionException {
        return trapType(UnitType.BABY_RAT);
    }
    public static boolean trapCat() throws GameActionException {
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
        return d1.dx*d2.dx+d1.dy*d2.dy <= 0;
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
    public static int steps(MapLocation start, MapLocation end) {
        return Math.max(Math.abs(start.x - end.x), Math.abs(start.y - end.y));
    }

    // micro for traps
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

    // return true if actually attacked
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
    // return true if actually attacked
    public static boolean holdLine() throws GameActionException {
        int safeDirections = getSafeDirections();
        int invisDirections = getInvisDirections();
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


        if (rc.isActionReady()) {
            for (RobotInfo enemy : enemyRobots) {
                if (enemy.location.distanceSquaredTo(rc.getLocation()) >= 9) continue;
                for (int i = 0; i < 9; i++) {
                    if (((invisDirections >> i) & 1) == 0) continue;
                    if (canPickUp(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), enemy)) {
                        //rc.setIndicatorDot(rc.getLocation().add(Direction.DIRECTION_ORDER[i]),255,255,255);
                        if (isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                        } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), Direction.DIRECTION_ORDER[i], enemy.location, enemy.getType().visionConeRadiusSquared)) {
                            Vision.turn(Direction.DIRECTION_ORDER[i]);
                        }
                        if (rc.canMove(Direction.DIRECTION_ORDER[i])) {
                            if (Direction.DIRECTION_ORDER[i] != Direction.CENTER)
                                rc.move(Direction.DIRECTION_ORDER[i]);
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                        continue;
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
                                        if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                            continue;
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
        }


        if (rc.isActionReady()) {
            for (RobotInfo enemy : enemyRobots) {
                if (enemy.location.distanceSquaredTo(rc.getLocation()) >= 9) continue;
                for (int i = 0; i < 9; i++) {
                    if (((safeDirections >> i) & 1) == 0) continue;
                    if (canPickUp(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), enemy)) {
                        //rc.setIndicatorDot(rc.getLocation().add(Direction.DIRECTION_ORDER[i]),255,255,255);
                        if (isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                        } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), Direction.DIRECTION_ORDER[i], enemy.location, enemy.getType().visionConeRadiusSquared)) {
                            Vision.turn(Direction.DIRECTION_ORDER[i]);
                        }
                        if (rc.canMove(Direction.DIRECTION_ORDER[i])) {
                            if (Direction.DIRECTION_ORDER[i] != Direction.CENTER)
                                rc.move(Direction.DIRECTION_ORDER[i]);
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                        continue;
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
                                        if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                            continue;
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
        }



        if(closestEnemy==null) return false;
        if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))){
            if(((invisDirections>>rc.getLocation().directionTo(closestEnemy.location).getDirectionOrderNum())&1) != 0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && ((invisDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateLeft().getDirectionOrderNum())&1) != 0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            } else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && ((invisDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateRight().getDirectionOrderNum())&1) != 0){
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }else if(((safeDirections>>rc.getLocation().directionTo(closestEnemy.location).getDirectionOrderNum())&1) != 0 && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && ((safeDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateRight().getDirectionOrderNum())&1) != 0 && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateRight()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateRight() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateRight());
            }
            else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && ((safeDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateLeft().getDirectionOrderNum())&1) != 0 && steps(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()),closestEnemy.location)%2==0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            }
        }else if(rc.getLocation().distanceSquaredTo(closestEnemy.location)>15)
            BugNavigator.moveTo(closestEnemy.location,true);

        if (canUseTrap()) trapMicro();

        if (rc.isMovementReady()) {
            for (int i = 0; i < 9; i++) {
                if (((invisDirections>>i)&1) > 0 && rc.canMove(Direction.DIRECTION_ORDER[i]) && Direction.DIRECTION_ORDER[i]!=Direction.CENTER && 15>=rc.getLocation().add(Direction.DIRECTION_ORDER[i]).distanceSquaredTo(closestEnemy.location)) {
                    scratch();
                    rc.move(Direction.DIRECTION_ORDER[i]);
                    scratch();
                    break;
                }
            }
        }
        if (rc.isMovementReady()) {
            for (int i = 0; i < 9; i++) {
                if (rc.canMove(Direction.DIRECTION_ORDER[i])) {
                    if(!canUseTrap()){
                        scratch();
                    }
                    if(Direction.DIRECTION_ORDER[i]==Direction.CENTER)
                        break;
                    rc.move(Direction.DIRECTION_ORDER[i]);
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
    public static boolean moveIn() throws GameActionException {
        int invisDirections = getInvisDirections();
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


        if (rc.isActionReady()) {
            for (RobotInfo enemy : enemyRobots) {
                if (enemy.location.distanceSquaredTo(rc.getLocation()) >= 9) continue;
                for (int i = 0; i < 9; i++) {
                    if (((invisDirections >> i) & 1) == 0) continue;
                    if (canPickUp(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), enemy)) {
                        //rc.setIndicatorDot(rc.getLocation().add(Direction.DIRECTION_ORDER[i]),255,255,255);
                        if (isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), rc.getDirection(), enemy.location, enemy.getType().visionConeRadiusSquared)) {

                        } else if (rc.canTurn() && isWithinVision(rc.getLocation().add(Direction.DIRECTION_ORDER[i]), Direction.DIRECTION_ORDER[i], enemy.location, enemy.getType().visionConeRadiusSquared)) {
                            Vision.turn(Direction.DIRECTION_ORDER[i]);
                        }
                        if (rc.canMove(Direction.DIRECTION_ORDER[i])) {
                            if (Direction.DIRECTION_ORDER[i] != Direction.CENTER)
                                rc.move(Direction.DIRECTION_ORDER[i]);
                            if (rc.canCarryRat(enemy.location)) {
                                rc.carryRat(enemy.location);
                                enemyRobots = rc.senseNearbyRobots(-1, opponentTeam);
                                closestEnemy = null;
                                for (RobotInfo info : enemyRobots) {
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                        continue;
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
                                        if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                            continue;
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
        }


        if (rc.isActionReady()) {
            for (RobotInfo enemy : enemyRobots) {
                if (enemy.location.distanceSquaredTo(rc.getLocation()) >= 9) continue;
                for (Direction dir : Direction.allDirections()) {
                    if (canPickUp(rc.getLocation().add(dir), enemy)) {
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
                                    if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                        continue;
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
                                        if (Vision.hasSeenLocation(info.location) && !Vision.canReach(info.location))
                                            continue;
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
        }


        if(closestEnemy==null) return false;
        scratch();
        if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location))){
            if((invisDirections>>rc.getLocation().directionTo(closestEnemy.location).getDirectionOrderNum()) != 0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location)).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location) && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location));
            }else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()) && (invisDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateLeft().getDirectionOrderNum()) != 0) {
                if(rc.getLocation().add(rc.getLocation().directionTo(closestEnemy.location).rotateLeft()).directionTo(closestEnemy.location)==rc.getLocation().directionTo(closestEnemy.location).rotateLeft() && rc.canTurn()){
                    Vision.turn(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
                }
                rc.move(rc.getLocation().directionTo(closestEnemy.location).rotateLeft());
            } else if(rc.canMove(rc.getLocation().directionTo(closestEnemy.location).rotateRight()) && (invisDirections>>rc.getLocation().directionTo(closestEnemy.location).rotateRight().getDirectionOrderNum()) != 0){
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
            for (int i = 1; i < 9; i++) {
                if (((invisDirections>>i)&1) != 0 && rc.canMove(Direction.DIRECTION_ORDER[i]) && 15>=rc.getLocation().add(Direction.DIRECTION_ORDER[i]).distanceSquaredTo(closestEnemy.location)) {
                    scratch();
                    rc.move(Direction.DIRECTION_ORDER[i]);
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
    public static boolean attack() throws GameActionException{
        if(rc.getCarrying()!=null) {
            if (rc.getCarrying().getTeam().equals(myTeam)) return false;
            gunner();
        }

        //if (rc.getRawCheese() >= minerReturnThreshold) return false;

        //if (enemyRobots.length == 1 && enemyRobots[0].getType() != UnitType.RAT_KING && Miner.shouldBeMiner()) return onevone();
        if(closestEnemy==null) {
            if(catRobots.length>0){
                catMicro();
            }
            return false;
        }
        if(closestEnemy.health-rc.getHealth()>13 || squeaksReadLastRound+2<enemyRobots.length){
            holdLine();
        }else if(squeaksReadLastRound>=enemyRobots.length){
            moveIn();
        }else{
            holdLine();
        }
        if(rc.isActionReady()){
            for(int i =0; i<8; i++){
                if(rc.canAttack(rc.getLocation().add(adjacentDirections[i]))){
                    rc.attack(rc.getLocation().add(adjacentDirections[i]));
                }
            }
        }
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
        int safeDirs = getSafeDirections();
        if(rc.getCarrying()==null){
            holdingRounds=0;
            return;
        }
        //rc.setIndicatorString("gunner");
        if(rc.canThrowRat() && closestEnemyKing!=null){
            if(rc.getLocation().distanceSquaredTo(closestEnemyKing)<=15){
                if(rc.canTurn()) {
                    Vision.turn(rc.getLocation().directionTo(closestEnemyKing));
                    if (rc.canThrowRat()) rc.throwRat();
                }
            }
        }
        if(!rc.isActionReady() && closestEnemy != null) {
            if ((safeDirs&1) > 0) return;
            for(int i = 1; i < 9; i++){
                if (((safeDirs>>i)&1) != 0) {
                    if (rc.canMove(Direction.DIRECTION_ORDER[i])) {
                        rc.move(Direction.DIRECTION_ORDER[i]);
                        break;
                    }
                }
            }
            return;
        }
        //rc.setIndicatorString("can shoot");
        //TODO move to frontline/ move in to throw
        if(closestEnemy!=null && rc.isActionReady()){
            MapLocation x = closestEnemy.location;
            x = x.add(Direction.NORTH);
            x = x.add(Direction.NORTH);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.SOUTH))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.SOUTHEAST);
            x = x.add(Direction.SOUTHEAST);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.WEST))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.SOUTHWEST);
            x = x.add(Direction.SOUTHWEST);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.NORTH))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.NORTHWEST);
            x = x.add(Direction.NORTHWEST);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.EAST))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.NORTH);
            x = x.add(Direction.NORTH);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.SOUTHEAST))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.EAST);
            x = x.add(Direction.EAST);
            x = x.add(Direction.EAST);
            x = x.add(Direction.EAST);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.SOUTHWEST))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.SOUTH);
            x = x.add(Direction.SOUTH);
            x = x.add(Direction.SOUTH);
            x = x.add(Direction.SOUTH);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.NORTHWEST))){
                Direction dir = rc.getLocation().directionTo(x);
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
            x = x.add(Direction.WEST);
            x = x.add(Direction.WEST);
            x = x.add(Direction.WEST);
            x = x.add(Direction.WEST);
            if(x.isAdjacentTo(rc.getLocation()) && (rc.canTurn() || rc.getDirection().equals(Direction.NORTHEAST))){
                Direction dir = rc.getLocation().directionTo(x);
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
        if(!rc.isActionReady())
            return;
        MapLocation x = rc.getLocation();
        x = x.add(Direction.NORTH);
        x = x.add(Direction.NORTH);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.NORTH);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.SOUTHEAST);
        x = x.add(Direction.SOUTHEAST);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.EAST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.SOUTHWEST);
        x = x.add(Direction.SOUTHWEST);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.SOUTH);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.NORTHEAST);
        x = x.add(Direction.NORTHEAST);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.WEST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.NORTH);
        x = x.add(Direction.NORTH);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.NORTHWEST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.EAST);
        x = x.add(Direction.EAST);
        x = x.add(Direction.EAST);
        x = x.add(Direction.EAST);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.NORTHEAST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.SOUTH);
        x = x.add(Direction.SOUTH);
        x = x.add(Direction.SOUTH);
        x = x.add(Direction.SOUTH);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.SOUTHEAST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }

        x = x.add(Direction.WEST);
        x = x.add(Direction.WEST);
        x = x.add(Direction.WEST);
        x = x.add(Direction.WEST);
        if (rc.onTheMap(x) ? (Vision.hasSeenLocationKnownToBeOnMap(x) && !Vision.sensePassability(x)) : (rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
            Vision.turn(Direction.SOUTHWEST);
            if (rc.canThrowRat()) {
                rc.throwRat();
                holdingRounds = 0;
                return;
            }
        }
        if(holdingRounds==8 || (!rc.isMovementReady() && (safeDirs&1) == 0)){
            //desperateThrow();
            Direction d = newBestThrowingDirection(rc.getCarrying());
            if(d!=null && rc.canTurn(d))
                Vision.turn(d);
            if(rc.canThrowRat())
                rc.throwRat();
            holdingRounds = 0;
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
                                //rc.setIndicatorDot(rc.getLocation(), 255, 255, 0);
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
