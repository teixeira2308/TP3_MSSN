package marine;

import aa.DNA;
import aa.Wander;
import ecosystem.Patch;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Sardine extends Fish {
    private final Terrain terrain;

    /** Geracao inicial. */
    public Sardine(PVector pos, PApplet p, SubPlot plt, Terrain terrain) {
        super(pos, 1f, 0.12f, p.color(250, 230, 90), p, plt);
        this.terrain = terrain;

        dna.maxSpeed = DNA.random(1.0f, 1.6f);
        dna.maxForce = DNA.random(4f, 6f);
        dna.visionDistance = DNA.random(1.4f, 1.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.8f * PApplet.PI;

        basalCost = 0.8f; moveCost = 0.6f; visionCost = 0.1f;
        energy = 10; maxEnergy = 40;
        minRepro = 25; reproCost = 10;
        foodValue = 12; minHunger = 0; maturityAge = 3;

        addBehaviors();
        initMotion();
    }

    /** Filho de 'parent'. */
    public Sardine(Sardine parent, boolean mutate) {
        super(parent, mutate);
        this.terrain = parent.terrain;
        addBehaviors();
    }

    private void addBehaviors() {
        addBehavior(new Wander(1f));
        addBehavior(new AvoidRocks(6f));
        addBehavior(new Schooling(2f));
        addBehavior(new SeekFood(1.5f, terrain));
        addBehavior(new Escape(5f));
    }

    @Override
    public Fish reproduce(boolean mutate) {
        return tryReproduce() ? new Sardine(this, mutate) : null;
    }

    @Override
    public void eat(Terrain terrain) {
        Patch patch = (Patch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getState() == MarineConstants.FOOD) {
            gain(MarineConstants.ENERGY_FROM_PLANKTON);
            patch.setFertile();
        }
    }
}