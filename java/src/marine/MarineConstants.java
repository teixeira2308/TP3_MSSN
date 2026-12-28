package marine;

import ecosystem.WorldConstants;

public class MarineConstants {
    public static double[] WINDOW = {-10, 10, -8, 8};
    public static float[] VIEWPORT = {0f, 0f, .7f, 1f};

    public static double[] PATCH_TYPE_PROB = {0.30, 0.20, 0.0, 0.50};
    public static int[][] TERRAIN_COLORS = {
            {8, 40, 95}, {190, 80, 90}, {14, 75, 120}, {30, 150, 110}
    };
    public static int MAJORITY_ITERATIONS = 2;
    public static int ROCK = WorldConstants.PatchType.OBSTACLE.ordinal();
    public static int FOOD = WorldConstants.PatchType.FOOD.ordinal();

    public static float ROCK_DAMAGE = 30f;
    public static float AVOID_DISTANCE = 0.8f;   // distancia a que um animal reage a um recife no seu caminho
    public static float ROCK_MARGIN = 0.25f;     // folga ao lado do corpo (meia celula ~0.17)
    public static float ENERGY_FROM_PLANKTON = 4f;
    public static final boolean MUTATE = true;

    public static int SARDINE_INI = 80, SARDINE_MAX = 400;
    public static int TUNA_INI = 8, TUNA_MAX = 20;
    public static int SHARK_INI = 2, SHARK_MAX = 4;
}