package testbot.Utils;

import battlecode.common.RobotController;

import java.util.Random;

public class Helper {
    public static Random rng;
    public static void init (RobotController rc) {
        rng = new Random(rc.getID());
    }
}
