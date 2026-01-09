package econbutnewattack.Roles.economybot.Utils;

import battlecode.common.*;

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

    public void attack(RobotController rc, RobotInfo enemy) throws GameActionException {
        MapLocation myLoc = rc.getLocation();
        MapLocation eLoc = enemy.location;
        int d = myLoc.distanceSquaredTo(eLoc);

        if (d <= 2) {

            // If can pick up
            if (rc.canCarryRat(enemy.location)) {
                rc.carryRat(enemy.location);
                if (rc.canThrowRat()) {
                    rc.throwRat();
                }
                return;
            }

            // Can't pick up
            // Move diagonally so enemy can't see → rotate → pick up → throw
            for (Direction d1 : Direction.allDirections()) {
                if(d1.dx ==0 ||d1.dy == 0) continue;

                MapLocation next = myLoc.add(d1);
                if (!rc.canMove(d1)) continue;

                // enemy cannot see next tile
                if (enemy.direction != enemy.location.directionTo(rc.getLocation())) {
                    rc.move(d1);

                    Direction face = rc.getLocation().directionTo(eLoc);
                    if (rc.canTurn(face)) rc.turn(face);

                    if (rc.canCarryRat(enemy.location)) {
                        rc.carryRat(enemy.location);
                        if (rc.canThrowRat()) {
                            rc.throwRat();
                        }
                        return;
                    }
                }
            }
        }

        // 3. If can pickup after moving in → move in then throw
        if (d > 2) {
            Direction in = myLoc.directionTo(eLoc);
            if (rc.canMove(in)) {
                rc.move(in);
                if (rc.canCarryRat(enemy.location)) {
                    rc.carryRat(enemy.location);
                    if (rc.canThrowRat()) {
                        rc.throwRat();
                    }
                    return;
                }
            }
        }

        // 4. Else attack
        if (rc.canAttack(enemy.location)) {
            rc.attack(enemy.location);
            return;
        }

        // 5. Fallback: HP comparison
        if (rc.getHealth() > enemy.health) {
            Direction in = myLoc.directionTo(eLoc);
            if (rc.canMove(in)) rc.move(in);
        } else {
            Direction away = eLoc.directionTo(myLoc);
            if (rc.canMove(away)) rc.move(away);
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

}
