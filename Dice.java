package DeadWoodBordGame;

import java.util.Random;

public class Dice{
    public static int roll(){
        Random die = new Random();
        return die.nextInt(6) + 1;
    }
}