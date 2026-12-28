package marine;

import aa.DNA;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

/** Nivel 2: caca sardinhas (se tiver fome) e foge de tubaroes. */
public class Tuna extends Fish {
    public Tuna(PVector pos, PApplet p, SubPlot plt) {
        super(pos, 0.5f, 0.22f, p.color(255, 130, 40), p, plt);

        dna.maxSpeed = DNA.random(1.6f, 2.2f);
        dna.maxForce = DNA.random(6f, 8f);
        dna.visionDistance = DNA.random(2.2f, 2.8f);
        dna.visionSafeDistance = 0.25f * dna.visionDistance;
        dna.visionAngle = 0.4f * PApplet.PI;

        energy = 30; maxEnergy = 60;
        minRepro = 55; reproCost = 45;
        foodValue = 80; minHunger = 48; maturityAge = 40;
        initMotion();
    }

    public Tuna(Tuna parent, boolean mutate) {
        super(parent, mutate);
    }

    @Override
    public Fish reproduce(boolean mutate) {
        Fish child = null;
        if (readyToReproduce()) {
            energy -= reproCost;
            child = new Tuna(this, mutate);
        }
        return child;
    }
}