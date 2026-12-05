package dla;

import java.util.List;

import processing.core.PApplet;
import processing.core.PVector;

public class Walker {
    public enum State {
        STOPPED,
        WANDER
    }
    

    private PVector pos;
    private State state;
    private int color;
    private static int radius = 2;
    public static int num_wanders = 0;
    public static int num_stopped = 0;
    public static float stickness = 1.0f; //probabilidade de colar ao tocar (0....1)

    public static float maxDist = 1;
 
    public Walker(PApplet p) {
        //pos = new PVector(p.random(p.width), p.random(p.height));
        float maxSpawn = PApplet.min(p.width, p.height) / 2f - 2;
        float spawn = PApplet.min(maxDist + 40, maxSpawn);

        pos = new PVector(p.width/2, p.height/2);
        PVector r = PVector.random2D();
        r.mult(spawn);
        pos.add(r);
        pos.x = PApplet.constrain(pos.x, 0, p.width);
        pos.y = PApplet.constrain(pos.y, 0, p.height);
        setState(p, State.WANDER);
    }

    public Walker(PApplet p, PVector pos) {
        this.pos = pos;
        setState(p, State.STOPPED);
    }

    public PVector getPos() {
        return pos;
    }

    public State getState() {
        return state;
    }

    public static int getRadius() {return radius;}

    public void setState(PApplet p, State state) {
        this.state = state;
        if (state == State.STOPPED) {
            color = p.color(0);
            num_stopped++;
            
            float d = PApplet.dist(pos.x, pos.y, p.width/2,p.height/2);
            if (d > maxDist) maxDist = d;
        } else {
            //color = p.color(255);
            num_wanders++;
        }
    } 

    public void updateState(PApplet p, CellularAutomata2 ca) {
        if  (state == State.STOPPED) return;

        Cell2 cell = ca.pixel2Cell(pos.x, pos.y);
        float limit2 = 4f * radius * radius; //(2*radius)^2

        for (Cell2 neighbor : cell.getNeighbors()) {
            List<Walker> list = neighbor.getWalkers();
            if (list == null) continue;

            for (int k = 0; k < list.size(); k++) {
                PVector q = list.get(k).getPos();
                float dx = pos.x - q.x, dy = pos.y - q.y;
                if (dx * dx + dy * dy < limit2) {
                    if (p.random(1) < stickness) {
                        setState(p, State.STOPPED);
                        num_wanders--;
                        ca.addWalker(this);
                    }
                    return;
                }
            }
        }
    }

    public void wander(PApplet p) {
        PVector step = PVector.random2D();
        pos.add(step);
        pos.lerp(new PVector(p.width/2, p.height/2), 0.0002f);
        pos.x = PApplet.constrain(pos.x, 0, p.width);
        pos.y = PApplet.constrain(pos.y, 0, p.height);
    }

    public void display(PApplet p) {
        int c;
        if (state == State.STOPPED) {
            //gradient: azul (centro) -> laranja (pontas)
            float d = PApplet.dist(pos.x, pos.y, p.width/2, p.height/2);
            float t = PApplet.constrain(d / maxDist, 0, 1);
            int azul = p.color(30, 80, 255);
            int laranja = p.color(255, 140, 0);
            c = p.lerpColor(azul, laranja, t);
        } else {
            c = p.color(255);
        }
        p.fill(c);
        p.circle(pos.x, pos.y, 2*radius);
    }
}
