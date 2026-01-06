package testbot.Utils;
import battlecode.common.*;

public class Pathfind {
    static MapLocation start, end, on_wall;
    static int moves, on_wall_time;
    static double line_length;
    static Direction last;
    static boolean turn;
    static String path;
    static Direction[] directions = {Direction.NORTH, Direction.NORTHEAST, Direction.EAST, Direction.SOUTHEAST, Direction.SOUTH, Direction.SOUTHWEST, Direction.WEST, Direction.NORTHWEST};

    public static double dist_line(MapLocation loc) {
        return Math.abs(ccw(loc, end, start)) / line_length;
    }

    static int ccw(MapLocation A, MapLocation B, MapLocation O) {
        return (A.x - O.x) * (B.y - O.y) - (B.x - O.x) * (A.y - O.y);
    }

    public static char MapLocation_to_char(MapLocation loc) {
        return (char) (loc.x << 6 | loc.y);
    }

    public MapLocation char_to_MapLocation(char c) {
        return new MapLocation(c >> 6, c & 63);
    }

    public static void bug(RobotController rc, MapLocation to) throws GameActionException {
        if (!rc.isMovementReady()) return;

        if (rc.getLocation().equals(to)) return;

        if (!to.equals(end)) {
//            rc.println("Resetting target " + end + " —> " + to);
            start = rc.getLocation();
            end = to;
            line_length = Math.sqrt(start.distanceSquaredTo(end));
            on_wall = null;
            moves = 0;
            path = "" + MapLocation_to_char(rc.getLocation());
            //nav_state = 0;
        }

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
            MapLocation cur = rc.getLocation().add(directions[i]);
            can_move[i] = rc.onTheMap(cur) && (rc.canMove(directions[i])/* TODO: && !dangerous(cur)*/);
        }

        if (on_wall != null) {
            int ordinal = last.ordinal();
            if (turn) {
                if (ordinal % 2 == 0) {
                    if (can_move[(ordinal + 6) % 8]) {
                        on_wall = null;
                    }
                } else {
                    if (can_move[(ordinal + 5) % 8]) {
                        on_wall = null;
                    }
                }
            } else {
                if (ordinal % 2 == 0) {
                    if (can_move[(ordinal + 2) % 8]) {
                        on_wall = null;
                    }
                } else {
                    if (can_move[(ordinal + 3) % 8]) {
                        on_wall = null;
                    }
                }
            }
        }

        Direction heuristic = rc.getLocation().directionTo(end);
        Direction optimal = heuristic;
        double min_dist_line = dist_line(rc.getLocation().add(optimal));
        double cur = dist_line(rc.getLocation().add(heuristic.rotateLeft()));
        if (cur < min_dist_line) {
            optimal = heuristic.rotateLeft();
            min_dist_line = cur;
        }
        cur = dist_line(rc.getLocation().add(heuristic.rotateRight()));
        if (cur < min_dist_line) optimal = heuristic.rotateRight();

        if (on_wall == null) {
            last = optimal;
            if (can_move[last.ordinal()]) {
//                rc.setIndicatorLine(rc.getLocation(), rc.getLocation().add(last), 0, 255, 255);
                rc.move(last);
                ++moves;
                path += (char) (rc.getLocation().x << 6 | rc.getLocation().y);
                if (path.length() > 3) {
                    if (path.charAt(0) == path.charAt(3)) {
                        rc.setIndicatorString("Reset due to repetition");
                        on_wall = null;
                    }
                    path = path.substring(1);
                }
                return;
            }

            on_wall = rc.getLocation();
            on_wall_time = moves;

            int i = last.ordinal();
            int left = 4;
            if (can_move[(i + 1) % 8]) left = 1;
            else if (can_move[(i + 2) % 8]) left = 2;
            else if (can_move[(i + 3) % 8]) left = 3;
            int right = 4;
            if (can_move[(i + 7) % 8]) right = 1;
            else if (can_move[(i + 6) % 8]) right = 2;
            else if (can_move[(i + 5) % 8]) right = 3;
            if (left == right) {
                turn = Helper.rng.nextDouble() < 0.5;
            } else {
                turn = left < right;
            }
            if (turn) {
                last = directions[(last.ordinal() + 3) % 8];
            } else {
                last = directions[(last.ordinal() + 5) % 8];
            }
        }

        rc.setIndicatorString("Turn: " + turn);
        if (turn) {
            last = directions[(last.ordinal() + 6) % 8];
            for (int i = 7; --i >= 0; ) {
                if (can_move[last.ordinal()]) break;
                last = last.rotateLeft();
            }
        } else {
            last = directions[(last.ordinal() + 2) % 8];
            for (int i = 7; --i >= 0; ) {
                if (can_move[last.ordinal()]) break;
                last = last.rotateRight();
            }
        }

//        rc.setIndicatorLine(rc.getLocation(), rc.getLocation().add(last), 0, 0, 255);
        if (can_move[last.ordinal()] && !rc.onTheMap(rc.getLocation().add(last))) {
            turn ^= true;
            for (int i = 8; --i >= 0;) can_move[i] &= rc.onTheMap(rc.getLocation().add(directions[i]));
            if (turn) {
                for (int i = 7; --i >= 0;) {
                    last = last.rotateLeft();
                    if (can_move[last.ordinal()]) break;
                }
            } else {
                for (int i = 7; --i >= 0;) {
                    last = last.rotateRight();
                    if (can_move[last.ordinal()]) break;
                }
            }
        }

        if (can_move[last.ordinal()]) {
            if (ccw(rc.getLocation(), end, start) * ccw(rc.getLocation().add(last), end, start) <= 0) {
                if (rc.getLocation().distanceSquaredTo(end) < on_wall.distanceSquaredTo(end)) {
                    on_wall = null;
                    if (can_move[optimal.ordinal()]) {
                        last = optimal;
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
