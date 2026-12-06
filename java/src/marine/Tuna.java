package marine;

import aa.DNA;
import aa.Wander;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Tuna extends Fish {

    public Tuna(PVector pos, PApplet p, SubPlot plt) {
        super(pos, 1.5f, 0.22f, p.color(255, 130, 40), p, plt);

        dna.maxSpeed = DNA.random(1.6f, 2.2f);
        dna.maxForce = DNA.random(6f, 8f);
        dna.visionDistance = DNA.random(2.2f, 2.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.4f * PApplet.PI;

        basalCost = 0.8f; moveCost = 0.4f; visionCost = 0.1f;
        energy = 30; maxEnergy = 60;
        minRepro = 52; reproCost = 25;
        foodValue = 30; minHunger = 45; maturityAge = 8;

        addBehaviors();
        initMotion();
    }

    public Tuna(Tuna parent, boolean mutate) {
        super(parent, mutate);
        addBehaviors();
    }

    private void addBehaviors() {
        addBehavior(new Wander(1f));
        addBehavior(new AvoidRocks(6f));
        addBehavior(new Hunt(4f));
        addBehavior(new Escape(5f));
    }

    @Override
    public Fish reproduce(boolean mutate) {
        return tryReproduce() ? new Tuna(this, mutate) : null;
    }
}