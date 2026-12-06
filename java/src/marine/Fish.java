package marine;

import aa.Boid;
import aa.DNA;
import aa.Eye;
import ecosystem.Patch;
import processing.core.PApplet;
import tools.SubPlot;
import processing.core.PVector;

public abstract class Fish extends Boid {
    protected PApplet p;
    protected SubPlot plt;

    protected float energy;
    private float age = 0;
    private boolean alive = true;

    protected Eye mateEye, preyEye, threatEye;

    protected float basalCost, moveCost, visionCost, reproCost;
    protected float maxEnergy, minRepro, minHunger;
    protected float foodValue, maturityAge;

    protected Fish(PVector pos, float mass, float radius, int color, PApplet p, SubPlot plt) {
        super(pos, mass, radius, color, p, plt);
        this.p = p;
        this.plt = plt;
    }

    protected Fish(Fish parent, boolean mutate) {
        super(parent.pos, parent.mass, parent.radius, parent.color, parent.p, parent.plt);
        this.p = parent.p;
        this.plt = parent.plt;

        dna = new DNA(parent.dna, mutate);

        basalCost = parent.basalCost;
        moveCost = parent.moveCost;
        visionCost = parent.visionCost;
        reproCost = parent.reproCost;
        maxEnergy = parent.maxEnergy;
        minRepro = parent.minRepro;
        minHunger = parent.minHunger;
        foodValue = parent.foodValue;
        maturityAge = parent.maturityAge;

        energy = parent.reproCost;
        pos.add(PVector.random2D().mult(2*radius));
        initMotion();
    }

    public abstract Fish reproduce(boolean mutate);

    protected boolean tryReproduce() {
        if (!alive || age < maturityAge || energy < minRepro)
            return false;
        energy -= reproCost;
        return true;
    }

    protected void initMotion() {
        vel.set(PVector.random2D().mult(dna.maxSpeed));
    }

    public void setMateEye(Eye e) {
        mateEye = e;
    }

    public void setPreyEye(Eye e) {
        preyEye = e;
    }

    public void setThreatEye(Eye e) {
        threatEye = e;
    }

    public void update(float dt) {
        age += dt;
        if (mateEye != null) mateEye.look();
        if (preyEye != null) preyEye.look();
        if (threatEye != null) threatEye.look();
        applyBehaviors(dt);
    }

    public void eat(Terrain terrain) {}

    public void consumeEnergy(float dt, Terrain terrain) {
        float v = vel.mag();
        energy -= (basalCost + moveCost * v * v + visionCost * dna.visionDistance) * dt;
        Patch patch = (Patch) terrain.world2Cell(pos.x, pos.y);
        if (patch.getState() == MarineConstants.ROCK) energy -= MarineConstants.ROCK_DAMAGE * dt;
    }

    public boolean die() {
        return !alive || energy < 0;
    }

    public void kill() {
        alive = false;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isHungry() {
        return energy < minHunger;
    }

    public void gain(float e) {
        energy = Math.min(maxEnergy, energy + e);
    }

    public float getFoodValue() {
        return foodValue;
    }

    public float getEnergy() {
        return energy;
    }
}
