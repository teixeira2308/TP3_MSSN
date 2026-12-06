package marine;

import physics.Body;
import processing.core.PApplet;
import tools.SubPlot;

import java.util.ArrayList;
import java.util.List;

public class Population {
    private String name;
    private int maxPop;
    private List<Fish> fish = new ArrayList<Fish>();
    private List<Body> bodies = new ArrayList<Body>();

    public Population(String name, int maxPop) {
        this.name = name;
        this.maxPop = maxPop;
    }

    public void add(Fish f) {
        fish.add(f);
        bodies.add(f);
    }

    public void update(float dt) {
        for (Fish f : fish)
            f.update(dt);
    }

    public void removeDead() {
        for (int i = fish.size() - 1; i >= 0; i--) {
            if (fish.get(i).die()) {
                fish.remove(i);
                bodies.remove(i);
            }
        }
    }

    public void display(PApplet p, SubPlot plt) {
        for (Fish f : fish)
            f.display(p, plt);
    }

    public String getName() {
        return name;
    }

    public int getMaxPop(){
        return maxPop;
    }

    public int size() {
        return fish.size();
    }

    public List<Fish> getFish() {
        return fish;
    }

    public List<Body> getBodies() {
        return bodies;
    }

    public float getMeanMaxSpeed() {
        if (fish.isEmpty())
            return 0;
        float s = 0;
        for (Fish f : fish)
            s += f.getDNA().maxSpeed;
        return s / fish.size();
    }

    public float getStdMaxSpeed() {
        if (fish.isEmpty())
            return 0;
        float m = getMeanMaxSpeed();
        float s = 0;
        for (Fish f : fish)
            s += Math.pow(f.getDNA().maxSpeed - m, 2);
        return (float) Math.sqrt(s / fish.size());
    }

    public float getMeanVision() {
        if (fish.isEmpty()) return 0;
        float s = 0;
        for (Fish f : fish)
            s += f.getDNA().visionDistance;
        return s / fish.size();
    }
}
