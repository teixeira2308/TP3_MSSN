package ecosystem;

public class WorldConstants {
    
    //World
    public final static double[] WINDOW = {-10, 10, -10, 10};

    //Terrain
    public final static int NROWS = 45;
    public final static int NCOLS = 60;
    public static enum PatchType {
        EMPTY, OBSTACLE, FERTILE, FOOD
    }
    public final static double[] PATCH_TYPE_PROB = {0.3f, 0.3f, 0.f, 0.7f};
    public final static int NSTATES = PatchType.values().length;
    public static final int[][] TERRAIN_COLORS = {
        {200+50, 200, 60}, {160, 30, 70}, {200, 200, 60}, {40, 200, 20}
    };
    public final static float[] REGENERATION_TIME = {10.f, 20.f};

    // Prey Population
    public final static float PREY_SIZE = .2f;
    public final static float PREY_MASS = 1f;
    public final static int INI_PREY_POPULATION = 100;
    public final static float INI_PREY_ENERGY = 10f;
    public final static float ENERGY_FROM_PLANT = 4f;
    public final static float PREY_ENERGY_TO_REPRODUCE = 25f;
    public static int[] PREY_COLOR = {80, 100, 220};
}
