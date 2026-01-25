package revert.Utils;

import battlecode.common.*;
import revert.Utils.Navigator;
import revert.Roles.Rush;
import revert.Utils.AdditionalClasses.Thrown;
import revert.Utils.BugNavigator;
import revert.Utils.Globals;
import revert.Utils.Vision;

import java.awt.*;
import java.util.ArrayList;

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

            RobotInfo gangb = null;

			for (RobotInfo enemy: enemyRobots) {
				int dist = loc.distanceSquaredTo(enemy.location);
				if (dist > 8 || enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
				if(!revert.Utils.Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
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
						if ((revert.Utils.Vision.hasSeenLocation(left) && !revert.Utils.Vision.isPassableWithDig(left)) && (revert.Utils.Vision.hasSeenLocation(right) && !revert.Utils.Vision.isPassableWithDig(right))) {
							if (multiple) {
								safe = false;
								break;
							}
							multiple = true;
						} else {
                            gangb = enemy;
                            if (multiple) {
                                safe = false;
                                break;
                            }
                            multiple = true;
						}
					}
				} else {
					if (dist != 5 && enemy.carryingRobot != null) {
						safe = false;
						break;
					}
                    if (enemy.health - (rc.getLocation().isAdjacentTo(enemy.location) && rc.isActionReady() ? 12 : 0) > rc.getHealth()) {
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

                //check gb

                /*
                if (gangb != null) {
                    for (RobotInfo ally: allyRobots) {
                        if (ally.location.distanceSquaredTo(gangb.location) <= 2 && ally.type.equals(UnitType.BABY_RAT) && gangb.location.isWithinDistanceSquared(ally.location, 20, ally.direction, ally.type.visionConeAngle)) {
                            if (gangb.health - 12 < ally.health || !ally.location.isWithinDistanceSquared(gangb.location, 20, gangb.direction, gangb.type.visionConeAngle)) {
                                gangb = null;
                                break;
                            }
                        }
                    }
                    if (gangb != null) {
                        for (RobotInfo ally: moreAllies) {
                            if (ally.location.distanceSquaredTo(gangb.location) <= 2 && ally.type.equals(UnitType.BABY_RAT) && gangb.location.isWithinDistanceSquared(ally.location, 20, ally.direction, ally.type.visionConeAngle)) {
                                if (gangb.health - 12 < ally.health || !ally.location.isWithinDistanceSquared(gangb.location, 20, gangb.direction, gangb.type.visionConeAngle)) {
                                    gangb = null;
                                    break;
                                }
                            }
                        }
                    }
                }

                 */

                if (gangb == null) {
                    safeDirections.add(attempt);
                    rc.setIndicatorDot(loc, 0, 0, 0);
                }
			}
		}
		return safeDirections;
	}

    public static int attackCheese (int health) {

        if (rc.getAllCheese() < 50) return 0; // low on cheese means don't use it to attack

        if (health <= 13) {
            if (health <= 10) return 0;
            if (health == 11) return 1;
            if (health == 12) return 2;
            return 5;
        }
        health = health-rc.getHealth();
        if (health <= 13) {
            if (health <= 10) return 0;
            if (health == 11) return 1;
            if (health == 12) return 2;
            return 5;
        }
        return 2;
    }

	public static boolean actionSelector() throws GameActionException{
		int type = 0;
		/*1: safe + pickup
		  2: safe + can gang bang
		  3: safe + can move in attack + wont incur movement cd penalty next turn (no strafing)
		  4: safe + is adjacent to enemy + can move back
		  5: invis + reduces distance to enemy
		  6: safe + reduces distance to enemy
		  7: just safe chilling
		  8: safe move back
		  9: gang bang
		  10: pick up
		  11: move in attack
		  12: bruh just disintegrate at this point
		 */





        ArrayList<Direction> safeDirs = getSafeDirections();
        String ahh = "";
        for (Direction d: safeDirs) ahh += d.toString();
        rc.setIndicatorString(ahh);

        boolean successful = false;

		switch(type){
            case 0:
                if (rc.getCarrying() != null) {
                    gunner();
                    if (rc.getCarrying() == null) successful = true;
                }

                if (successful) break;

			case 1: // safe + pickup
                if (rc.isActionReady()) {
                    for (RobotInfo enemy : enemyRobots) {
                        if (enemy.location.distanceSquaredTo(rc.getLocation()) < 9) {
                            boolean captured = false;
                            if (enemy.health < rc.getHealth()) {
                                for (Direction dir : safeDirs) {
                                    if (rc.getLocation().add(dir).isAdjacentTo(enemy.location)) {
                                        if (rc.canMove(dir) || dir == Direction.CENTER) {
                                            if (dir != Direction.CENTER) rc.move(dir);
                                            Direction target = rc.getLocation().directionTo(enemy.location);
                                            if (rc.getDirection() != target && rc.getDirection() != target.rotateRight() && rc.getDirection() != target.rotateLeft())
                                                Vision.turn(target);
                                            if (rc.canCarryRat(enemy.location))
                                                rc.carryRat(enemy.location);
                                            else
                                                rc.attack(enemy.location, attackCheese(enemy.health));
                                            captured = true;
                                            break;
                                        }
                                    }
                                }
                            } else {
                                for (Direction dir : safeDirs) {
                                    if (rc.getLocation().add(dir).isAdjacentTo(enemy.location)) {
                                        Direction uhoh = enemy.location.directionTo(rc.getLocation());
                                        if (uhoh != enemy.direction && uhoh != enemy.direction.rotateLeft() && uhoh != enemy.direction.rotateRight()) {
                                            if (rc.canMove(dir) || dir == Direction.CENTER) {
                                                if (dir != Direction.CENTER) rc.move(dir);
                                                Direction target = rc.getLocation().directionTo(enemy.location);
                                                if (rc.getDirection() != target && rc.getDirection() != target.rotateRight() && rc.getDirection() != target.rotateLeft())
                                                    Vision.turn(target);
                                                if (rc.canCarryRat(enemy.location))
                                                    rc.carryRat(enemy.location);
                                                else
                                                    rc.attack(enemy.location, attackCheese(enemy.health));
                                                captured = true;
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                            if (captured) {
                                successful = true;
                                break;
                            }
                        }
                    }
                }
                if (successful) break;


			case 2: // gang battle
				// should be automatic

			case 3: // safe + nonstrafing attack
                if (rc.isActionReady()) {
                    for (RobotInfo enemy : enemyRobots) {
                        if (enemy.location.distanceSquaredTo(rc.getLocation()) < 9) {
                            for (Direction dir : safeDirs) {
                                MapLocation loc = rc.getLocation().add(dir);
                                if (loc.isAdjacentTo(enemy.location)) {
                                    if (dir == Direction.CENTER || dir == rc.getDirection()) { // no need to turn before moving
                                        if (rc.canMove(dir) || dir == Direction.CENTER) {
                                            if (dir != Direction.CENTER) rc.move(dir);
                                            Direction target = rc.getLocation().directionTo(enemy.location);
                                            if (rc.getDirection() != target && rc.getDirection() != target.rotateRight() && rc.getDirection() != target.rotateLeft())
                                                Vision.turn(target);
                                            rc.attack(enemy.location, attackCheese(enemy.health));
                                            successful = true;
                                            break;
                                        }
                                    } else {
                                        Direction current = loc.directionTo(enemy.location);
                                        if (dir == current.rotateLeft() || dir == current || dir == current.rotateRight()) {
                                            if (rc.canMove(dir)) {
                                                Vision.turn(dir);
                                                rc.move(dir);
                                                rc.attack(enemy.location, attackCheese(enemy.health));
                                                successful = true;
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (successful) break;

			case 4: // safe + is adjacent to enemy + can move back
                if (closestEnemy != null) {
                    if (rc.getLocation().distanceSquaredTo(closestEnemy.location) <= 2) {
                        rc.setIndicatorString("AOE");
                        Direction bestDir = null;
                        int bestDist = rc.getLocation().distanceSquaredTo(closestEnemy.location);
                        for (Direction dir : safeDirs) {
                            rc.setIndicatorString(dir.toString());
                            int dist = rc.getLocation().add(dir).distanceSquaredTo(closestEnemy.location);
                            if (rc.canMove(dir)) {
                                if (dist > bestDist) {
                                    bestDist = dist;
                                    bestDir = dir;
                                }
                            }
                        }
                        if (bestDir != null) {
                            if (rc.getRawCheese() < 20 && rc.getGlobalCheese() < 120) {
                                if (rc.canAttack(closestEnemy.location))
                                    rc.attack(closestEnemy.location, attackCheese(closestEnemy.health));
                                rc.move(bestDir);
                            } else {
                                rc.move(bestDir);
                                MapLocation trap = rc.getLocation().add(bestDir.opposite());
                                if (rc.canPlaceRatTrap(trap)) rc.placeRatTrap(trap);
                            }
                            successful = true;
                        }
                    }
                }

                if (successful) break;


			case 5: // invis + reduces distance to enemy

                if (closestEnemy != null) {
                    int bestDist = rc.getLocation().distanceSquaredTo(closestEnemy.location);
                    Direction bestDir = null;
                    for (Direction dir : getInvisDirections()) {
                        if (rc.canMove(dir)) {
                            int closest = 10000;
                            MapLocation newLoc = rc.getLocation().add(dir);
                            for (RobotInfo enemy: enemyRobots) {
                                closest = Math.min(closest, newLoc.distanceSquaredTo(enemy.location));
                            }
                            if (closest < bestDist) {
                                bestDist = closest;
                                bestDir = dir;
                            }
                        }
                    }
                    if (bestDir != null) {
                        Vision.turn(bestDir);
                        rc.move(bestDir);
                        successful = true;
                    }
                }

                if (successful) break;

			case 6: // safe + reduces distance to enemy

                if (closestEnemy != null) {
                    int bestDist = rc.getLocation().distanceSquaredTo(closestEnemy.location);
                    Direction bestDir = null;
                    for (Direction dir : safeDirs) {
                        if (rc.canMove(dir)) {
                            int closest = 10000;
                            MapLocation newLoc = rc.getLocation().add(dir);
                            for (RobotInfo enemy: enemyRobots) {
                                closest = Math.min(closest, newLoc.distanceSquaredTo(enemy.location));
                            }
                            if (closest < bestDist) {
                                bestDist = closest;
                                bestDir = dir;
                            }
                        }
                    }
                    if (bestDir != null) {
                        Vision.turn(bestDir);
                        rc.move(bestDir);
                        successful = true;
                    }
                }

                if (successful) break;

            case 7:
                if (enemyRobots.length == 0) {
                    if (closestEnemy != null) {
                        Navigator.moveTo(closestEnemy.location, true);
                        successful = true;
                    } else if (enemySpotted != null) {
                        Vision.turn(rc.getLocation().directionTo(enemySpotted));
                    }
                }

		}

        RobotInfo[] nearbyEnemies = rc.senseNearbyRobots(-1, opponentTeam);
        MapLocation closest = null;
        for (RobotInfo ri: nearbyEnemies) {
            if (closest == null || closest.distanceSquaredTo(rc.getLocation()) > ri.location.distanceSquaredTo(rc.getLocation())) {
                closest = ri.location;
            }
        }
        if (closest != null && rc.canTurn()) {
            Vision.turn(rc.getLocation().directionTo(closest));
        }

        return successful || nearbyEnemies.length > 0 || enemyRobots.length > 0;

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

	public static ArrayList<Direction> getInvisDirections () throws GameActionException {
		ArrayList<Direction> safeDirections = new ArrayList<>();
		for (Direction attempt: Direction.DIRECTION_ORDER) {
			boolean invis = true;
			MapLocation loc = rc.getLocation().add(attempt);
			if(!rc.canMove(attempt) && !rc.canRemoveDirt(loc))
				continue;
			for (RobotInfo enemy: enemyRobots) {
				if (enemy.getType().equals(UnitType.RAT_KING)||enemy.getCarryingRobot()!=null) continue;
				if(!revert.Utils.Vision.isWithinVision(enemy.location,enemy.direction,loc,enemy.getType().visionConeRadiusSquared))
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

	public static int damageToCheese(int dam){
		if(dam<=10)
			return 0;
		return (dam-11)*(dam-11)+1;
	}
	public static void catMicro() throws GameActionException {
		for(RobotInfo cat:catRobots){
			if(rc.isCooperation()) {
				revert.Utils.Vision.turn(rc.getLocation().directionTo(cat.location));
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
					if (revert.Utils.Vision.hasSeenLocation(info.location) && !revert.Utils.Vision.canReach(info.location)) continue;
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

	public static void gunner () throws GameActionException {
		holdingRounds++;
		ArrayList<Direction> safeDirs = getSafeDirections();
		if (rc.getCarrying() == null) {
			holdingRounds = 0;
			return;
		}
		rc.setIndicatorString("gunner");
		if (rc.canThrowRat() && closestEnemyKing != null) {
			if (rc.getLocation().distanceSquaredTo(closestEnemyKing) <= 15) {
				if (rc.canTurn() || rc.getLocation().directionTo(closestEnemyKing) == rc.getDirection()) {
					revert.Utils.Vision.turn(rc.getLocation().directionTo(closestEnemyKing));
					if (rc.canThrowRat()) rc.throwRat();
				}
			}
		}
		if (!rc.isActionReady() && closestEnemy != null) {
			for (int i = 0; i < safeDirs.size(); i++) {
				if (safeDirs.get(i) == Direction.CENTER)
					break;
				if (rc.canMove(safeDirs.get(i))) {
					rc.move(safeDirs.get(i));
					break;
				}
			}
			return;
		}
		rc.setIndicatorString("can shoot");

        if (rc.isActionReady() && safeDirs.contains(Direction.CENTER)) {
            Direction shoot = rc.getDirection();
            MapLocation loc = rc.getLocation().add(shoot);
            if (Vision.sensePassability(loc) && !rc.canSenseRobotAtLocation(loc) && rc.canSenseRobotAtLocation(loc.add(shoot)) && rc.senseRobotAtLocation(loc.add(shoot)).getTeam().equals(opponentTeam)) {
                rc.throwRat();
            }
            if (rc.canTurn()) {
                shoot = shoot.rotateLeft();
                loc = rc.getLocation().add(shoot);
                if (Vision.sensePassability(loc) && !rc.canSenseRobotAtLocation(loc) && rc.canSenseRobotAtLocation(loc.add(shoot)) && rc.senseRobotAtLocation(loc.add(shoot)).getTeam().equals(opponentTeam)) {
                    Vision.turn(shoot);
                    rc.throwRat();
                }
                shoot = rc.getDirection().rotateRight();
                loc = rc.getLocation().add(shoot);
                if (Vision.sensePassability(loc) && !rc.canSenseRobotAtLocation(loc) && rc.canSenseRobotAtLocation(loc.add(shoot)) && rc.senseRobotAtLocation(loc.add(shoot)).getTeam().equals(opponentTeam)) {
                    Vision.turn(shoot);
                    rc.throwRat();
                }
            }
        }



		//TODO move to frontline/ move in to throw
		if (closestEnemy != null) {
			for (int i = 0; i < 8; i++) {
				MapLocation x = closestEnemy.location.add(adjacentDirections[i]).add(adjacentDirections[i]);
				if (x.isAdjacentTo(rc.getLocation()) && safeDirs.contains(rc.getLocation().directionTo(x)) && (rc.canTurn(rc.getLocation().add(rc.getLocation().directionTo(x)).directionTo(closestEnemy.location)) || rc.getLocation().add(rc.getLocation().directionTo(x)).directionTo(closestEnemy.location) == rc.getDirection())) {
					Direction dir = rc.getLocation().directionTo(x);
					MapLocation loc = rc.getLocation().add(dir);
					if (rc.canMove(dir) || dir == Direction.CENTER) {
						if (dir != Direction.CENTER)
							rc.move(dir);
						revert.Utils.Vision.turn(rc.getLocation().directionTo(closestEnemy.location));
						if (rc.canThrowRat()) {
							rc.throwRat();
							holdingRounds = 0;
							return;
						}
					}
				}
			}
		}
		if (!rc.isActionReady())
			return;
		for (int j = 0; j < 8; j++) {
			MapLocation x = rc.getLocation().add(adjacentDirections[j]).add(adjacentDirections[j]);
			if ((revert.Utils.Vision.hasSeenLocation(x) && (revert.Utils.Vision.isWall(x) || revert.Utils.Vision.isDirt(x))) || (!rc.onTheMap(x) && rc.onTheMap(x.add(x.directionTo(rc.getLocation()))))) {
				revert.Utils.Vision.turn(adjacentDirections[j]);
				if (rc.canThrowRat()) {
					rc.throwRat();
					holdingRounds = 0;
					return;
				}
			}
		}
		if (holdingRounds == 8 || (!rc.isMovementReady() && !safeDirs.contains(Direction.CENTER))) {
			//desperateThrow();
			Direction d = newBestThrowingDirection(rc.getCarrying());
			if (d != null && rc.canTurn(d))
				Vision.turn(d);
			if (rc.canThrowRat())
				rc.throwRat();
			holdingRounds = 0;
		}
        Vision.turnJustBecause();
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

	public static boolean attackType (UnitType type) throws GameActionException {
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
					if (rc.getRawCheese() == 0 && rc.getGlobalCheese() < safeCheeseReserve / 2) boost = 0;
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
	public static boolean attackKing () throws GameActionException {
		return attackType(UnitType.RAT_KING);
	}
	public static boolean attackBaby () throws GameActionException {
		return attackType(UnitType.BABY_RAT);
	}
	public static boolean attackCat () throws GameActionException {
		return attackType(UnitType.CAT);
	}

}
