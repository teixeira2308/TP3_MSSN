package marine;

import aa.DNA;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

/** Nivel 3 (topo): caca atuns. */
public class Shark extends Fish {
    public Shark(PVector pos, PApplet p, SubPlot plt) {
        super(pos, 0.2f, 0.4f, p.color(210, 210, 225), p, plt);

        dna.maxSpeed = DNA.random(2.0f, 2.6f);
        dna.maxForce = DNA.random(8f, 10f);
        dna.visionDistance = DNA.random(3.2f, 3.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.35f * PApplet.PI;

        energy = 80; maxEnergy = 100;
        minRepro = 90; reproCost = 50;
        foodValue = 0; minHunger = 50; maturityAge = 90;
        initMotion();
    }

    public Shark(Shark parent, boolean mutate) {
        super(parent, mutate);
    }

    @Override
    public Fish reproduce(boolean mutate) {
        Fish child = null;
        if (readyToReproduce()) {
            energy -= reproCost;
            child = new Shark(this, mutate);
        }
        return child;
    }
}