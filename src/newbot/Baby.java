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
            if(closestKing.equals(kingPos[0]))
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
        if (numKings < 2 && rc.getGlobalCheese() > 3000) {
            if (General.makeGeneral()) {
                King.isGeneral = true;
                return;
            }
        }

        if(role == 0){
            Miner.run();
        } else {
            Soldier.run();
        }
















        if (rc.canTurn()) Vision.turn(Vision.bestTurn());












        turns+=1;

    }
}