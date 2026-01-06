package testbot.Utils;
import battlecode.common.*;

public class Pathfind {
    MapLocation start, end, on_wall;
    int moves, on_wall_time;
    Direction last;
    boolean turn;
    String path;
    Direction[] directions = {Direction.NORTH, Direction.NORTHEAST, Direction.EAST, Direction.SOUTHEAST, Direction.SOUTH, Direction.SOUTHWEST, Direction.WEST, Direction.NORTHWEST};




    void lookAround (RobotController rc) throws GameActionException {
        int[] score = {0, 0, 0, 0, 0, 0, 0, 0};

    }



    static int ccw(MapLocation A, MapLocation B, MapLocation O) {
        return (A.x - O.x) * (B.y - O.y) - (B.x - O.x) * (A.y - O.y);
    }

    public char MapLocation_to_char(MapLocation loc) {
        return (char) (loc.x << 6 | loc.y);
    }

    public MapLocation char_to_location(char c) {
        return new MapLocation(c >> 6, c & 63);
    }
    
    public void bug(RobotController rc, MapLocation to) throws GameActionException {
        if (!rc.isMovementReady()) return;

        if (rc.getLocation().equals(to)) return;

        rc.setIndicatorLine(rc.getLocation(), to, 255, 255, 0);

        /*
        if (!to.equals(end)) {
            rc.println("Resetting target " + end + " —> " + to);
            start = rc.getLocation();
            end = to;
            on_wall = null;
            moves = 0;
            path = "" + MapLocation_to_char(rc.getLocation());
        }
        */

        if (start.equals(end)) {
            rc.setIndicatorDot(end, 0, 255, 0);
        } else {
            rc.setIndicatorLine(start, end, 0, 255, 0);
        }

        if (rc.getLocation().equals(on_wall) && moves > on_wall_time) {
            on_wall = null;
        }


        boolean[] can_move = new boolean[8];
        for (int i = 8; --i >= 0; ) {
            can_move[i] = rc.canMove(directions[i])/* && !dangerous(rc.getLocation().add(directions[i]))*/;
        }

        if (on_wall == null) {
            last = rc.getLocation().directionTo(end);
            if (can_move[last.ordinal()]) {
                rc.setIndicatorLine(rc.getLocation(), rc.getLocation().add(last), 0, 255, 255);
                rc.move(last);
                ++moves;
                path += (char) (rc.getLocation().x << 6 | rc.getLocation().y);
                if (path.length() > 3) {
                    if (path.charAt(0) == path.charAt(3)) {
                        //System.out.println("Reset due to repetition");
                        on_wall = null;
                    }
                    path = path.substring(1);
                }
                return;
            }

            on_wall = rc.getLocation();
            on_wall_time = moves;
            turn = Helper.rng.nextDouble() < 0.5;
            if (turn) {
                last = directions[(last.ordinal() + 3) % 8];
            } else {
                last = directions[(last.ordinal() + 5) % 8];
            }
        }

        //("Turn: " + turn);
        if (turn) {
            last = directions[(last.ordinal() + 5) % 8];
            for (int i = 7; --i >= 0; ) {
                if (can_move[last.ordinal()]) break;
                last = last.rotateLeft();
            }
        } else {
            last = directions[(last.ordinal() + 3) % 8];
            for (int i = 7; --i >= 0; ) {
                if (can_move[last.ordinal()]) break;
                last = last.rotateRight();
            }
        }

        rc.setIndicatorLine(rc.getLocation(), rc.getLocation().add(last), 0, 0, 255);
        if (rc.canMove(last)) {
            if (ccw(rc.getLocation(), end, start) * ccw(rc.getLocation().add(last), end, start) <= 0) {
                if (rc.getLocation().distanceSquaredTo(end) < on_wall.distanceSquaredTo(end)) {
                    on_wall = null;
                    if (can_move[rc.getLocation().directionTo(end).ordinal()]) {
                        last = rc.getLocation().directionTo(end);
                    }
                }
            }
            rc.move(last);
            ++moves;
            path += MapLocation_to_char(rc.getLocation());
            if (path.length() > 3) path = path.substring(1);
        }
    }
}
