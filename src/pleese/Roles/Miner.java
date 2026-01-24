package pleese.Roles;

import battlecode.common.*;
import pleese.Utils.*;

public class Miner extends Globals {

    final static int minerFlatReturnThreshold = 20;
    final static int rawCheeseMaximum = 250;
    final static int minerNumMines = 3;

    final static Direction[] mineDirections = {
            Direction.CENTER,
            Direction.NORTH,
            Direction.NORTHEAST,
            Direction.EAST,
            Direction.SOUTHEAST,
            Direction.SOUTH,
            Direction.SOUTHWEST,
            Direction.WEST,
            Direction.NORTHWEST
    };

    // MINE MANAGEMENT ----------------------------------------------------- //

    // TODO mid to late game, get's stuck in its own "bubble", struggles to explore especially if the enemy has taken area, because then
    // TODO they will go into combat and return to king less (look at map rift, rows, ruins...)
    // TODO possible solution? when a king spawns, set some immediately to explorer / rush (spawn comms), rather than going through all known mines

    // TODO what to do when enemy seen while has cheese or while returning

    // TODO variable cheese pickup (new balance changes)
    // TODO variable cheese choosing (dist, dist to king, amount)

    // TODO for faraway mines, recursive squeak locations? (a lot of times we get there but never make it back because of enemies or cats)

    public static MapLocation[] mines = new MapLocation[144];
    public static FastSet minesSeen = new FastSet();
    public static int minesSize = 0;
    public static int minesPointer = 0;

    public static MapLocation newKing = null;
    public static int totalCheese = 0, nonEmpty = 0;

    // TODO think more about how adding more mines eg. when exploring should impact the current mine and upto (it's definitely super sus atm)
    public static void addMineLocation(MapLocation loc, boolean takeMine) throws GameActionException {
        if (minesSize == 144 || minesSeen.contains(loc)) return;
        minesSeen.add(loc);
        mines[minesSize++] = loc;

        if (mine == null && takeMine) {
            mine = loc;
            mineIndex = minesSize - 1;
        }

        if (rc.getType() == UnitType.RAT_KING) System.out.println("new mine loc (king): " + loc.x + ", " + loc.y);

        // symmetry
        int[] possibleSymmetries = Symmetry.getPossibleSymmetries();
        if (possibleSymmetries.length == 1) {
            loc = Symmetry.symmetricallyOpposite(loc, possibleSymmetries[0]);

            if (minesSize == 144 || minesSeen.contains(loc)) return;
            minesSeen.add(loc);
            mines[minesSize++] = loc;

            if (rc.getType() == UnitType.RAT_KING) System.out.println("new mine loc (king): " + loc.x + ", " + loc.y);
        }
    }

    public static void listenForMineLocations() throws GameActionException {
        for (Message msg : newestSqueaks) {
            int bytes = msg.getBytes();
            if (bytes >= 0 && (bytes & (1 << 26)) != 0) {
                bytes &= 0b111111111111;
                addMineLocation(new MapLocation(bytes >> 6, bytes & 63), false);
            }
        }

        for (int i = 10; i < 20; i += 2) {
            int x = rc.readSharedArray(i);
            int y = rc.readSharedArray(i + 1);
            if (x + y > 0) {
                addMineLocation(new MapLocation(x, y), false);
            }
        }
    }

    public static MapLocation getNextMineLocation() throws GameActionException {
        if (minesPointer >= minesSize) {
            minesPointer = 0;
            return null;
        }

        if (minesPointer >= 2) {
            int a = rng.nextInt(minesPointer);
            int b = rng.nextInt(minesPointer - 1);
            if (b >= a) b += 1;

            MapLocation tmp = mines[a];
            mines[a] = mines[b];
            mines[b] = tmp;
        }

        mineIndex = minesPointer;
        minesPointer += rng.nextInt(Math.max(3, minesSize)) + 1;
        return mines[mineIndex];
    }

    public static void shareMineLocations() throws GameActionException {
        if (rc.getType() == UnitType.RAT_KING) {
            // not the first king
            if ((rc.readSharedArray(63)>>3*(rc.getRoundNum()%3))%8 != 0) return;

            for (int i = 10; i < 20; i += 2) {
                MapLocation loc = getNextMineLocation();
                if (loc == null) loc = getNextMineLocation();
                if (loc == null) break;

                rc.writeSharedArray(i, loc.x);
                rc.writeSharedArray(i + 1, loc.y);
            }
        }
        else {
            if (hasSqueaked) return;
            if (newKing != null) {
                rc.squeak(((newKing.x << 6) + newKing.y) | (1 << 26) | (1 << 28));
                newKing = null;
            }
            else if (mine != null) {
                rc.squeak(((mine.x << 6) + mine.y) | (1 << 26));
            }
        }
    }

    // MINING -------------------------------------------------------------- //

    static MapLocation mine = null;
    static int mineIndex = -1;
    static MapLocation cheese = null;
    public static Boolean returningToKing = false;

    public static int returnThreshold() throws GameActionException {
        int res = Math.min(rc.getGlobalCheese(), minerFlatReturnThreshold);

        // return res;

        if (closestEnemyKing == null) {
            debug("no enemy king for calculating return threshold...", 10);
            return res;
        }

        int distanceToAllyKing = rc.getLocation().distanceSquaredTo(closestKing);
        int distanceToEnemyKing = rc.getLocation().distanceSquaredTo(closestEnemyKing);
        int distanceBetweenKings = closestKing.distanceSquaredTo(closestEnemyKing);

        if (distanceToAllyKing >= distanceToEnemyKing) return res;
        if (distanceBetweenKings >= distanceToEnemyKing) return res;

        return Math.max(minerFlatReturnThreshold, distanceToAllyKing / 5);
    }

    // TODO: consider more than just distance to self? eg best way to pick up multiple, or if another rat is closer
    // TODO: [map: testTube], include cheese you can't reach but give up if you don't get there after some time? otherwise parts of mines are unused
    public static MapLocation findNearbyCheeseAndStoreMines() throws GameActionException {
        MapLocation cheeseRes = null;
        MapLocation potential = null;
        double bestScore = 9999999;

        for (MapInfo map : surroundings) {
            MapLocation loc = map.getMapLocation();

            if (map.hasCheeseMine()) {
                addMineLocation(loc, true);
                potential = loc;
            }

            // if (!Vision.canReach(loc)) continue;

            if (mine == null && myId % 2 == 0) continue;

            int cheeseAmount = map.getCheeseAmount() - 1;
            if (cheeseAmount > 0) {
                double newScore = (double)rc.getLocation().distanceSquaredTo(loc) * (double)(rawCheeseMaximum - rc.getRawCheese()) / (double)(cheeseAmount);
                if (newScore < bestScore) {
                    cheeseRes = loc;
                    bestScore = newScore;
                }
                totalCheese += cheeseAmount;
                nonEmpty++;
            }
        }

        // should make a new king here
        if (nonEmpty >= newKingSquaresThreshold && totalCheese >= newKingCheeseThreshold && potential != null) {
            newKing = potential;
            System.out.println("calling for new king at: " + potential.x + ", " + potential.y);
        }

        return cheeseRes;
    }

    public static void returnToKing(boolean urgent) throws GameActionException {
        rc.setIndicatorString("miner: returning to king");

        if (rc.getRawCheese() == 0) {
            returningToKing = false;
            return;
        }

        Direction dirToKing = rc.getLocation().directionTo(closestKing);
        MapLocation loc = closestKing.add(closestKing.directionTo(rc.getLocation()));

        if (!rc.canTransferCheese(loc, rc.getRawCheese())) {
            if (rc.canTurn()) Vision.turn(dirToKing);
        }

        if (!rc.canTransferCheese(loc, rc.getRawCheese())) {
            Navigator.moveTo(closestKing, true);
            loc = closestKing.add(closestKing.directionTo(rc.getLocation()));
        }

        if (rc.canTransferCheese(loc, rc.getRawCheese())) {
            rc.transferCheese(loc, rc.getRawCheese());
            shareMineLocations();
            returningToKing = false;

            if (mine != null) {
                // set current mine to mine[0]
                mines[mineIndex] = mines[0];
                mines[0] = mine;
            }

            mine = getNextMineLocation();
            if (rc.canTurn()) Vision.turn(dirToKing.opposite());
            return;
        }

        if (!urgent && rc.getRawCheese() <= rawCheeseMaximum) for (Direction d: adjacentDirections) {
            if (rc.canPickUpCheese(rc.getLocation().add(d))) {
                pickUpCheese(rc.getLocation().add(d));
            }
        }
    }

    public static Boolean shouldLeaveMine(MapLocation mineLoc) throws GameActionException {
        boolean seenSelf = false;

        for (Direction dir : mineDirections) {
            MapLocation loc = mineLoc.add(dir);
            // if its your current location, then you own the mine :)
            if (loc.equals(rc.getLocation())) seenSelf = true;
            if (rc.canSenseRobotAtLocation(loc)) {
                if (!seenSelf) return true;
                if (rc.senseRobotAtLocation(loc).getType().isRatKingType()) return true;
            }
        }
        return false;
    }

    // TODO: give up on a mine if it takes too long? (like explore)
    public static boolean lookForCheese() throws GameActionException {
        // try to place a trap at (+1, +1) and (-1, -1)
        // if (rc.canPlaceRatTrap(mine.add(Direction.NORTHEAST))) rc.placeRatTrap(mine.add(Direction.NORTHEAST));
        // if (rc.canPlaceRatTrap(mine.add(Direction.SOUTHWEST))) rc.placeRatTrap(mine.add(Direction.SOUTHWEST));

        // if im at the mine, go to the next mine
        if (shouldLeaveMine(mine)) {
            mine = getNextMineLocation();
            if (mine == null) return false;
        }

        // move towards mine
        if (!(rc.getLocation().equals(mine))) {
            Navigator.moveTo(mine, Math.max(Math.abs(mine.x-rc.getLocation().x), Math.abs(mine.y-rc.getLocation().y)) > 2);
        }

        // if the current mine is occupied, go to the next mine
        if (shouldLeaveMine(mine)) {
            mine = getNextMineLocation();
            if (mine != null && rc.canTurn()) Vision.turn(rc.getLocation().directionTo(mine));
        }

        // if im at the mine, spin
        if (rc.getLocation().equals(mine)) {
            if (myId % 2 == 0) Vision.turn(rc.getDirection().rotateLeft().rotateLeft());
            else Vision.turn(rc.getDirection().rotateRight().rotateRight());
        }
        return true;
    }

    public static boolean pickUpCheese() throws GameActionException {
        // check that the cheese is still there
        if (rc.canSenseLocation(cheese) && rc.senseMapInfo(cheese).getCheeseAmount() <= 1) {
            cheese = null;
            return false;
        }

        if (!rc.canPickUpCheese(cheese)) {
            Navigator.moveTo(cheese, true);
        }

        if (rc.canPickUpCheese(cheese)) {
            pickUpCheese(cheese);
            cheese = null;

            // check to return if i have a lot of cheese
            if (rc.getRawCheese() >= returnThreshold()) {
                returningToKing = true;
                returnToKing(false);
                return true;
            }

            return false;
        }
        return true;
    }

    // RUN ----------------------------------------------------------------- //

    public static boolean run() throws GameActionException {
        if (cheese != null) rc.setIndicatorLine(rc.getLocation(), cheese, 255, 255, 0);
        // return to king
        if (returningToKing) {
            returnToKing(false);
            return true;
        }

        MapLocation needSacrifice = Comms.getSacrifices();
        if (needSacrifice != null) {
            BugNavigator.moveTo(needSacrifice, true);
            if (rc.getLocation().distanceSquaredTo(needSacrifice) <= 8 && rc.canBecomeRatKing())
                rc.becomeRatKing();
            return true;
        }

        totalCheese = 0;
        nonEmpty = 0;

        listenForMineLocations();
        cheese = findNearbyCheeseAndStoreMines();

        if (cheese == null && mine == null) return false;

        // pick up cheese
        if (cheese == null) {
            if (!lookForCheese()) return false;
        }

        if (cheese != null && pickUpCheese()) {
            rc.setIndicatorString("miner: picking up cheese");
        }
        else {
            rc.setIndicatorString("miner: searching between mines");
        }
        return true;
    }
}