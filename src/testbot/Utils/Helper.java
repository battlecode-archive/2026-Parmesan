package testbot.Utils;

import battlecode.common.RobotController;

import java.util.Random;

public class Helper {
    public static Random rng;
    public static int width, height;
    public static int roundNum;
    public static void init (RobotController rc) {
        rng = new Random(rc.getID());
        width = rc.getMapWidth();
        height = rc.getMapHeight();
    }
    public static void startTurn () {
        roundNum++;
    }
}
