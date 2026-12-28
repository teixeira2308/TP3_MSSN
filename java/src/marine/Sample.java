package marine;

/** Registo do estado do ecossistema num instante (uma linha do CSV de resultados). */
public class Sample {
    public static final String CSV_HEADER =
            "t,sardinhas,atuns,tubaroes,plancton,vel_sardinha,vel_atum,vel_tubarao,vis_sardinha,vis_atum,vis_tubarao";

    private final float time;
    private final int numSardines, numTunas, numSharks, food;
    private final float speedSardines, speedTunas, speedSharks;
    private final float visionSardines, visionTunas, visionSharks;

    public Sample(float time, Population sardines, Population tunas, Population sharks, int food) {
        this.time = time;
        this.food = food;
        numSardines = sardines.size();
        numTunas = tunas.size();
        numSharks = sharks.size();
        speedSardines = sardines.getMeanMaxSpeed();
        speedTunas = tunas.getMeanMaxSpeed();
        speedSharks = sharks.getMeanMaxSpeed();
        visionSardines = sardines.getMeanVision();
        visionTunas = tunas.getMeanVision();
        visionSharks = sharks.getMeanVision();
    }

    public String toCSV() {
        return String.format(java.util.Locale.US, "%.1f,%d,%d,%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f",
                time, numSardines, numTunas, numSharks, food,
                speedSardines, speedTunas, speedSharks, visionSardines, visionTunas, visionSharks);
    }

    public float getTime() { return time; }
    public int getNumSardines() { return numSardines; }
    public int getNumTunas() { return numTunas; }
    public int getNumSharks() { return numSharks; }
    public int getFood() { return food; }
    public float getSpeedSardines() { return speedSardines; }
    public float getSpeedTunas() { return speedTunas; }
    public float getSpeedSharks() { return speedSharks; }
}