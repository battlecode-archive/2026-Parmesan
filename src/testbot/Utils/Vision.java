package testbot.Utils;

import battlecode.common.*;

import java.awt.*;

class MapKnown {
	boolean isPassable, isWall, isDirt, hasCheeseMine;
	int cheeseAmount;
	TrapType trap;
	MapKnown (MapInfo mi) {
		isPassable = mi.isPassable();
		isWall = mi.isWall();
		isDirt = mi.isDirt();
		hasCheeseMine = mi.hasCheeseMine();
		cheeseAmount = mi.getCheeseAmount();
		trap = mi.getTrap();
	}
	MapKnown () {
		isPassable = isWall = isDirt = hasCheeseMine = false;
		cheeseAmount = 0;
		trap = TrapType.NONE;
	}
}

public class Vision {
	static int[][] lastSeen;
	static MapKnown[][] map;
	static Direction[] directions = {Direction.NORTH, Direction.NORTHEAST, Direction.EAST, Direction.SOUTHEAST, Direction.SOUTH, Direction.SOUTHWEST, Direction.WEST, Direction.NORTHWEST};

	public static void lookAround (RobotController rc) throws GameActionException {
		MapInfo[] mis = rc.senseNearbyMapInfos();
		for (MapInfo mi : mis) {
			lastSeen[mi.getMapLocation().x][mi.getMapLocation().y] = Helper.roundNum;
			map[mi.getMapLocation().x][mi.getMapLocation().y] = new MapKnown(mi);
		}
	}

	public static Direction bestTurn (RobotController rc) throws GameActionException {
		int[] score = {0, 0, 0, 0, 0, 0, 0, 0};
		// to save bytecode checking only 4 directions might be better

		int x = rc.getLocation().x, y = rc.getLocation().y;
		if (0 <= x-1) {
			if (0 <= x - 2) {
				if (0 <= y - 1) {
					if (!map[x - 2][y - 1].isWall)
						score[5] += Helper.roundNum - lastSeen[x - 2][y - 1];
					if (!map[x - 2][y - 1].isWall)
						score[6] += Helper.roundNum - lastSeen[x - 2][y - 1];
				}
				if (!map[x - 2][y].isWall)
					score[5] += Helper.roundNum - lastSeen[x - 2][y];
				if (!map[x - 2][y].isWall)
					score[6] += Helper.roundNum - lastSeen[x - 2][y];
				if (!map[x - 2][y].isWall)
					score[7] += Helper.roundNum - lastSeen[x - 2][y];
				if (y + 1 < Helper.height) {
					if (!map[x - 2][y + 1].isWall)
						score[6] += Helper.roundNum - lastSeen[x - 2][y + 1];
					if (!map[x - 2][y + 1].isWall)
						score[7] += Helper.roundNum - lastSeen[x - 2][y + 1];
				}
			}
			if (0 <= y - 1) {
				if (0 <= y - 2) {
					if (!map[x - 1][y - 2].isWall)
						score[4] += Helper.roundNum - lastSeen[x - 1][y - 2];
					if (!map[x - 1][y - 2].isWall)
						score[5] += Helper.roundNum - lastSeen[x - 1][y - 2];
				}
				if (!map[x - 1][y - 1].isWall)
					score[4] += Helper.roundNum - lastSeen[x - 1][y - 1];
				if (!map[x - 1][y - 1].isWall)
					score[5] += Helper.roundNum - lastSeen[x - 1][y - 1];
				if (!map[x - 1][y - 1].isWall)
					score[6] += Helper.roundNum - lastSeen[x - 1][y - 1];
			}
			if (!map[x - 1][y].isWall)
				score[5] += Helper.roundNum - lastSeen[x - 1][y];
			if (!map[x - 1][y].isWall)
				score[6] += Helper.roundNum - lastSeen[x - 1][y];
			if (!map[x - 1][y].isWall)
				score[7] += Helper.roundNum - lastSeen[x - 1][y];
			if (y + 1 < Helper.height) {
				if (!map[x - 1][y + 1].isWall)
					score[6] += Helper.roundNum - lastSeen[x - 1][y + 1];
				if (!map[x - 1][y + 1].isWall)
					score[7] += Helper.roundNum - lastSeen[x - 1][y + 1];
				if (!map[x - 1][y + 1].isWall)
					score[0] += Helper.roundNum - lastSeen[x - 1][y + 1];
				if (y + 2 < Helper.height) {
					if (!map[x - 1][y + 2].isWall)
						score[7] += Helper.roundNum - lastSeen[x - 1][y + 2];
					if (!map[x - 1][y + 2].isWall)
						score[0] += Helper.roundNum - lastSeen[x - 1][y + 2];
				}
			}
		}
		if (0 <= y - 1) {
			if (0 <= y - 2) {
				if (!map[x][y - 2].isWall)
					score[3] += Helper.roundNum - lastSeen[x][y - 2];
				if (!map[x][y - 2].isWall)
					score[4] += Helper.roundNum - lastSeen[x][y - 2];
				if (!map[x][y - 2].isWall)
					score[5] += Helper.roundNum - lastSeen[x][y - 2];
			}
			if (!map[x][y - 1].isWall)
				score[3] += Helper.roundNum - lastSeen[x][y - 1];
			if (!map[x][y - 1].isWall)
				score[4] += Helper.roundNum - lastSeen[x][y - 1];
			if (!map[x][y - 1].isWall)
				score[5] += Helper.roundNum - lastSeen[x][y - 1];
		}
		if (y + 1 < Helper.height) {
			if (!map[x][y + 1].isWall)
				score[7] += Helper.roundNum - lastSeen[x][y + 1];
			if (!map[x][y + 1].isWall)
				score[0] += Helper.roundNum - lastSeen[x][y + 1];
			if (!map[x][y + 1].isWall)
				score[1] += Helper.roundNum - lastSeen[x][y + 1];
			if (y + 2 < Helper.height) {
				if (!map[x][y + 2].isWall)
					score[7] += Helper.roundNum - lastSeen[x][y + 2];
				if (!map[x][y + 2].isWall)
					score[0] += Helper.roundNum - lastSeen[x][y + 2];
				if (!map[x][y + 2].isWall)
					score[1] += Helper.roundNum - lastSeen[x][y + 2];
			}
		}
		if (x + 1 < Helper.width) {
			if (0 <= y - 1) {
				if (0 <= y - 2) {
					if (!map[x + 1][y - 2].isWall)
						score[3] += Helper.roundNum - lastSeen[x + 1][y - 2];
					if (!map[x + 1][y - 2].isWall)
						score[4] += Helper.roundNum - lastSeen[x + 1][y - 2];
				}
				if (!map[x + 1][y - 1].isWall)
					score[2] += Helper.roundNum - lastSeen[x + 1][y - 1];
				if (!map[x + 1][y - 1].isWall)
					score[3] += Helper.roundNum - lastSeen[x + 1][y - 1];
				if (!map[x + 1][y - 1].isWall)
					score[4] += Helper.roundNum - lastSeen[x + 1][y - 1];
			}
			if (!map[x + 1][y].isWall)
				score[1] += Helper.roundNum - lastSeen[x + 1][y];
			if (!map[x + 1][y].isWall)
				score[2] += Helper.roundNum - lastSeen[x + 1][y];
			if (!map[x + 1][y].isWall)
				score[3] += Helper.roundNum - lastSeen[x + 1][y];
			if (y + 1 < Helper.height) {
				if (!map[x + 1][y + 1].isWall)
					score[0] += Helper.roundNum - lastSeen[x + 1][y + 1];
				if (!map[x + 1][y + 1].isWall)
					score[1] += Helper.roundNum - lastSeen[x + 1][y + 1];
				if (!map[x + 1][y + 1].isWall)
					score[2] += Helper.roundNum - lastSeen[x + 1][y + 1];
				if (y + 2 < Helper.height) {
					if (!map[x + 1][y + 2].isWall)
						score[0] += Helper.roundNum - lastSeen[x + 1][y + 2];
					if (!map[x + 1][y + 2].isWall)
						score[1] += Helper.roundNum - lastSeen[x + 1][y + 2];
				}
			}
			if (x+2 < Helper.width) {
				if (0 <= y - 1) {
					if (!map[x + 2][y - 1].isWall)
						score[2] += Helper.roundNum - lastSeen[x + 2][y - 1];
					if (!map[x + 2][y - 1].isWall)
						score[3] += Helper.roundNum - lastSeen[x + 2][y - 1];
				}
				if (!map[x + 2][y].isWall)
					score[1] += Helper.roundNum - lastSeen[x + 2][y];
				if (!map[x + 2][y].isWall)
					score[2] += Helper.roundNum - lastSeen[x + 2][y];
				if (!map[x + 2][y].isWall)
					score[3] += Helper.roundNum - lastSeen[x + 2][y];
				if (y + 1 < Helper.height) {
					if (!map[x + 2][y + 1].isWall)
						score[1] += Helper.roundNum - lastSeen[x + 2][y + 1];
					if (!map[x + 2][y + 1].isWall)
						score[2] += Helper.roundNum - lastSeen[x + 2][y + 1];
				}
			}
		}
		int best = 0;
		for (int i = 1; i < 8; i++) if (score[i] > score[best]) best = i;
		return directions[best];
	}

	public static void placeTrap (MapLocation loc, TrapType trap) throws  GameActionException {
		map[loc.x][loc.y].trap = trap;
	}

	public static void digDirt (MapLocation loc) throws GameActionException {
		map[loc.x][loc.y].isDirt = false;
		map[loc.x][loc.y].isPassable = !map[loc.x][loc.y].isWall;
	}

	public static void placeDirt (MapLocation loc) throws GameActionException {
		map[loc.x][loc.y].isDirt = true;
		map[loc.x][loc.y].isPassable = false;
	}

	public static void init (RobotController rc) throws GameActionException {
		lastSeen = new int[Helper.width][Helper.height];
		for (int i = 0; i < Helper.width; i++)
			for (int j = 0; j < Helper.height; j++)
				lastSeen[i][j] = -3000;
		map = new MapKnown[Helper.width][Helper.height];
	}

	public static void startTurn (RobotController rc) throws GameActionException {
		lookAround(rc);
	}
}
