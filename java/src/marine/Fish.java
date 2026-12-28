package marine;

import aa.AvoidObstacle;
import aa.Evade;
import aa.Eye;
import aa.Pursuit;
import aa.Seek;
import aa.Wander;
import ecosystem.Animal;
import physics.Body;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

/**
 * Animal marinho. Estende o Animal do professor (energia, morte, consumo de energia) e
 * escolhe em cada frame UMA accao por prioridade, aplicada com o Boid.applyBehavior(i, dt):
 * evitar recife > fugir > perseguir > procurar plancton > cardume > vaguear.
 */
public abstract class Fish extends Animal {
    // posicao de cada comportamento na lista (todos os Fish tem os mesmos 6)
    protected static final int AVOID = 0, EVADE = 1, PURSUE = 2, SEEK = 3, FLOCK = 4, WANDER = 5;

    protected PApplet p;
    protected SubPlot plt;

    private float age = 0;
    private boolean alive = true;

    protected Eye obstacleEye, mateEye;
    protected TargetEye preyEye, threatEye;
    protected FoodEye foodEye;

    protected float maxEnergy, minRepro, minHunger, reproCost, foodValue, maturityAge;

    /** Geracao inicial. */
    protected Fish(PVector pos, float mass, float radius, int color, PApplet p, SubPlot plt) {
        super(pos, mass, radius, color, p, plt);
        this.p = p;
        this.plt = plt;
        addBehavior(new AvoidObstacle(1));
        addBehavior(new Evade(1));
        addBehavior(new Pursuit(1));
        addBehavior(new Seek(1));
        addBehavior(new Flocking(1));
        addBehavior(new Wander(1));
    }

    /** Filho de 'parent' (o Animal copia os comportamentos e o DNA, com mutacao opcional). */
    protected Fish(Fish parent, boolean mutate) {
        super(parent, mutate, parent.p, parent.plt);
        this.p = parent.p;
        this.plt = parent.plt;
        maxEnergy = parent.maxEnergy;
        minRepro = parent.minRepro;
        minHunger = parent.minHunger;
        reproCost = parent.reproCost;
        foodValue = parent.foodValue;
        maturityAge = parent.maturityAge;
        energy = parent.reproCost;
        pos.add(PVector.random2D().mult(2 * radius));
        initMotion();
    }

    protected void initMotion() {
        vel.set(PVector.random2D().mult(dna.maxSpeed));
    }

    // ---- olhos (ligados pelo MarineWorld) ----
    public void setObstacleEye(Eye e) { obstacleEye = e; eye = e; }
    public void setMateEye(Eye e) { mateEye = e; }
    public void setPreyEye(TargetEye e) { preyEye = e; }
    public void setThreatEye(TargetEye e) { threatEye = e; }
    public void setFoodEye(FoodEye e) { foodEye = e; }

    // ---- comportamento ----
    public void update(float dt) {
        age += dt;
        obstacleEye.look();
        if (mateEye != null) mateEye.look();
        if (preyEye != null) preyEye.look();
        if (threatEye != null) threatEye.look();
        if (foodEye != null) foodEye.look();

        int action = chooseAction();
        setEye(eyeFor(action));
        applyBehavior(action, dt);
    }

    private int chooseAction() {
        if (rockAhead()) return AVOID;
        if (threatEye != null && threatEye.getTarget() != null) return EVADE;
        if (preyEye != null && isHungry() && preyEye.getTarget() != null) return PURSUE;
        if (foodEye != null && foodEye.getTarget() != null) return SEEK;
        if (mateEye != null && !mateEye.getFarSight().isEmpty()) return FLOCK;
        return WANDER;
    }

    /** Ha um recife no caminho: a frente, perto e dentro de um corredor com a largura do corpo? */
    private boolean rockAhead() {
        float speed = vel.mag();
        if (speed < 0.2f) return false;
        PVector ahead = PVector.div(vel, speed);
        for (Body rock : obstacleEye.getFarSight()) {
            PVector r = PVector.sub(rock.getPos(), pos);
            float forward = PVector.dot(r, ahead);
            float lateral = Math.abs(ahead.x * r.y - ahead.y * r.x);
            if (forward > 0 && forward < MarineConstants.AVOID_DISTANCE
                    && lateral < radius + MarineConstants.ROCK_MARGIN)
                return true;
        }
        return false;
    }

    private Eye eyeFor(int action) {
        switch (action) {
            case EVADE:  return threatEye;
            case PURSUE: return preyEye;
            case SEEK:   return foodEye;
            case FLOCK:  return mateEye;
            default:     return obstacleEye;
        }
    }

    // ---- energia, predacao e reproducao ----
    @Override
    public void eat(ecosystem.Terrain terrain) { }

    @Override
    public boolean die() {
        if (super.die()) alive = false;     // um animal morto de fome tambem deixa de ser alvo
        return !alive;
    }

    protected boolean readyToReproduce() {
        return alive && age >= maturityAge && energy >= minRepro;
    }

    @Override
    public abstract Fish reproduce(boolean mutate);

    public void kill() { alive = false; }
    public boolean isAlive() { return alive; }
    public boolean isHungry() { return energy < minHunger; }
    public void gain(float e) { energy = Math.min(maxEnergy, energy + e); }
    public float getFoodValue() { return foodValue; }
    public float getEnergy() { return energy; }
}