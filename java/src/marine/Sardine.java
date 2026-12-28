package marine;

import aa.DNA;
import ecosystem.Patch;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

/** Nivel 1: come plancton (celulas do terreno), forma cardume, foge de atuns. */
public class Sardine extends Fish {
    private final Terrain terrain;

    public Sardine(PVector pos, PApplet p, SubPlot plt, Terrain terrain) {
        super(pos, 1f, 0.12f, p.color(250, 230, 90), p, plt);
        this.terrain = terrain;

        dna.maxSpeed = DNA.random(1.0f, 1.6f);
        dna.maxForce = DNA.random(4f, 6f);
        dna.visionDistance = DNA.random(1.4f, 1.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.8f * PApplet.PI;

        energy = 10; maxEnergy = 40;
        minRepro = 25; reproCost = 10;
        foodValue = 14; minHunger = 0; maturityAge = 3;
        initMotion();
    }

    public Sardine(Sardine parent, boolean mutate) {
        super(parent, mutate);
        this.terrain = parent.terrain;
    }

    @Override
    public Fish reproduce(boolean mutate) {
        Fish child = null;
        if (readyToReproduce()) {
            energy -= reproCost;
            child = new Sardine(this, mutate);
        }
        return child;
    }

    @Override
    public void eat(ecosystem.Terrain terrain) {
        Patch patch = (Patch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getState() == MarineConstants.FOOD) {
            gain(MarineConstants.ENERGY_FROM_PLANKTON);
            patch.setFertile();
        }
    }
}