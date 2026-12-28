package marine;

import aa.Eye;
import ecosystem.Patch;
import ecosystem.WorldConstants;
import physics.Body;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

import java.util.ArrayList;
import java.util.List;

public class MarineWorld {
    private PApplet p;
    private SubPlot plt;

    private Terrain terrain;
    private List<Body> obstacles;
    private Population sardines = new Population("sardinha", MarineConstants.SARDINE_MAX);
    private Population tunas = new Population("atum", MarineConstants.TUNA_MAX);
    private Population sharks = new Population("tubarao", MarineConstants.SHARK_MAX);

    public MarineWorld(PApplet p, SubPlot plt) {
        this.p = p;
        this.plt = plt;

        terrain = new Terrain(p, plt);
        terrain.setStateColors(colors());
        terrain.initSea(MarineConstants.PATCH_TYPE_PROB);
        for (int i = 0; i < MarineConstants.MAJORITY_ITERATIONS; i++)
            terrain.majorityRule();
        obstacles = terrain.getObstacles();
        for (int i = 0; i < MarineConstants.SARDINE_INI; i++)
            spawn(new Sardine(randomFreePos(), p, plt, terrain), sardines);
        for (int i = 0; i < MarineConstants.TUNA_INI; i++)
            spawn(new Tuna(randomFreePos(), p, plt), tunas);
        for (int i = 0; i < MarineConstants.SHARK_INI; i++)
            spawn(new Shark(randomFreePos(), p, plt), sharks);
    }

    private int[] colors() {
        int[] c = new int[WorldConstants.NSTATES];
        for (int i = 0; i < c.length; i++)
            c[i] = p.color(MarineConstants.TERRAIN_COLORS[i][0],
                    MarineConstants.TERRAIN_COLORS[i][1],
                    MarineConstants.TERRAIN_COLORS[i][2]);
        return c;
    }

    private PVector randomFreePos() {
        double[] w = MarineConstants.WINDOW;
        PVector pos = null;
        for (int k = 0; k < 50; k++) {
            pos = new PVector(p.random((float) w[0], (float) w[1]), p.random((float) w[2], (float) w[3]));
            Patch patch = (Patch) terrain.world2Cell(pos.x, pos.y);
            if (patch.getState() != MarineConstants.ROCK) break;
        }
        return pos;
    }

    private void spawn(Fish f, Population pop) {
        attachEyes(f);
        pop.add(f);
    }

    private void attachEyes(Fish f) {
        f.setObstacleEye(new Eye(f, obstacles));
        if (f instanceof Sardine) {
            f.setMateEye(new Eye(f, sardines.getBodies()));
            f.setThreatEye(new TargetEye(f, tunas.getBodies()));
            f.setFoodEye(new FoodEye(f, terrain));
        } else if (f instanceof Tuna) {
            f.setPreyEye(new TargetEye(f, sardines.getBodies()));
            f.setThreatEye(new TargetEye(f, sharks.getBodies()));
        } else {
            f.setPreyEye(new TargetEye(f, tunas.getBodies()));
        }
    }

    public void update(float dt) {
        terrain.regenerate();

        sardines.update(dt);
        tunas.update(dt);
        sharks.update(dt);

        for (Fish f : sardines.getFish())
            f.eat(terrain);
        predation(tunas, sardines);
        predation(sharks, tunas);

        for (Fish f : sardines.getFish())
            f.energy_consumption(dt, terrain);
        for (Fish f : tunas.getFish())
            f.energy_consumption(dt, terrain);
        for (Fish f : sharks.getFish())
            f.energy_consumption(dt, terrain);

        sardines.removeDead();
        tunas.removeDead();
        sharks.removeDead();

        reproduce(sardines);
        reproduce(tunas);
        reproduce(sharks);
    }

    private void predation(Population hunters, Population preys) {
        for (Fish h : hunters.getFish()) {
            if (!h.isHungry())
                continue;
            for (Fish q : preys.getFish()) {
                if (!q.isAlive())
                    continue;
                if (PVector.dist(h.getPos(), q.getPos()) < h.getRadius() + q.getRadius()) {
                    h.gain(q.getFoodValue());
                    q.kill();
                    break;
                }
            }
        }
    }

    private void reproduce(Population pop) {
        List<Fish> kids = new ArrayList<Fish>();
        for (Fish f : pop.getFish()) {
            if (pop.size() + kids.size() >= pop.getMaxPop())
                break;
            Fish c = f.reproduce(MarineConstants.MUTATE);
            if (c != null)
                kids.add(c);
        }
        for (Fish c : kids)
            spawn(c, pop);
    }

    public void display(PApplet p, SubPlot plt) {
        terrain.display(p);
        sardines.display(p, plt);
        tunas.display(p, plt);
        sharks.display(p, plt);
    }

    public Population getSardines() {
        return sardines;
    }

    public Population getTunas() {
        return tunas;
    }

    public Population getSharks() {
        return sharks;
    }

    public int getFoodCount() {
        return terrain.countState(MarineConstants.FOOD);
    }
}