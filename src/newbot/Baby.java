package newbot;

import battlecode.common.*;
import newbot.Roles.*;
import newbot.Utils.*;

public class Baby extends Globals {


    static int role = 0; // 0: mine, 1: soldier
    static int turns = 0;
    static int kingid = -1;
    public static void run () throws GameActionException {
        Attack.attack(rc);
        if(turns == 1) {
            if(closestKing==kingPos[0])
                role = 0;
            else
                role = 1;
       }
        if(kingPos[1]==null)
            role = 0;
        if(role==0)
            rc.setIndicatorString("miner");
        else
            rc.setIndicatorString("soldier");
        if (numKings < 2) {
            if (General.makeGeneral()) {
                King.isGeneral = true;
                return;
            }
        }

        if(role == 0){
            if(enemyRobots.length>0 && rc.getLocation().distanceSquaredTo(kingPos[0])<25){
                Miner.returnToKing(true);
            } else {
                if (Miner.shouldBeMiner())
                    Miner.run();
                else
                    Movement.explore();
            }
        } else {
            Soldier.run();
        }




























        turns+=1;

    }
}