package marine;

import aa.DNA;
import aa.Wander;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Shark extends Fish {

    public Shark(PVector pos, PApplet p, SubPlot plt) {
        super(pos, 2f, 0.4f, p.color(210, 210, 225), p, plt);

        dna.maxSpeed = DNA.random(2.0f, 2.6f);
        dna.maxForce = DNA.random(8f, 10f);
        dna.visionDistance = DNA.random(3.2f, 3.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.35f * PApplet.PI;

        basalCost = 1.0f; moveCost = 0.4f; visionCost = 0.1f;
        energy = 80; maxEnergy = 100;
        minRepro = 90; reproCost = 40;
        foodValue = 0; minHunger = 70; maturityAge = 15;

        addBehaviors();
        initMotion();
    }

    public Shark(Shark parent, boolean mutate) {
        super(parent, mutate);
        addBehaviors();
    }

    private void addBehaviors() {
        addBehavior(new Wander(1f));
        addBehavior(new AvoidRocks(6f));
        addBehavior(new Hunt(4f));
    }

    @Override
    public Fish reproduce(boolean mutate) {
        return tryReproduce() ? new Shark(this, mutate) : null;
    }
}