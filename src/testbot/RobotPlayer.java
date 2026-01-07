package testbot;

import battlecode.common.*;

import testbot.Utils.*;

import java.util.Random;
public class RobotPlayer {
    public static void run (RobotController rc) throws GameActionException {
        Globals.init(rc);
        Helper.init(rc);
        Vision.init();
        Comms.init(rc);
        while (true) {
            try {
                System.out.println('a');
                System.out.println(Clock.getBytecodeNum());
                Helper.startTurn(rc);
                System.out.println(Clock.getBytecodeNum());
                Vision.startTurn();
                System.out.println(Clock.getBytecodeNum());
                Comms.startTurn(rc);
                System.out.println(Clock.getBytecodeNum());
                switch (rc.getType()){
                    case UnitType.BABY_RAT: Baby.run(rc); break;
                    case UnitType.RAT_KING: King.run(rc); break;
                }
                Clock.yield();
            }
            catch (GameActionException e) {
                System.out.println("GameActionException");
                e.printStackTrace();

            } catch (Exception e) {
                System.out.println("Exception");
                e.printStackTrace();
            }
        }
    }
}
