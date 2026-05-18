import java.util.Random;

public class Dice{
    private static final Random RNG = new Random();

    public static int roll() {
        return RNG.nextInt(6) + 1;
    }
}
