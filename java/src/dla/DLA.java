package dla;

import java.util.ArrayList;
import java.util.List;

import dla.Walker.State;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PVector;
import setup.IProcessing;

public class DLA implements IProcessing{

    private enum Shape { POINT, LINE, CIRCLE, SQUARE, TRIANGLE, CROSS}

    private List<Walker> wanderers;
    private List<Walker> stopped;
    private int NUM_WALKERS = 200;
    private int NUM_STEPS_PER_FRAME = 100;
    private CellularAutomata2 ca;
    private Shape currentShape = Shape.POINT;
    private boolean paused = false;

    private int toolBarHeight = 30;
    private int btnW = 70;
    private int btnGap = 5;

    @Override
    public void setup(PApplet p) {
        restart(p, Shape.POINT);
    }

    private void restart(PApplet p, Shape shape) {
        currentShape = shape;

        Walker.num_stopped = 0;
        Walker.num_wanders = 0;
        Walker.maxDist = 1;

        wanderers = new ArrayList<Walker>();
        stopped = new ArrayList<Walker>();
        ca = new CellularAutomata2(p, p.height / 4, p.width / 4, 1, 1);

        buildShape(p, shape);

        for (int i = 0; i < NUM_WALKERS; i++) wanderers.add(new Walker(p));
    }

    private void addSeed(PApplet p, float x, float y) {
        x = PApplet.constrain(x, 0, p.width - 1);
        y = PApplet.constrain(y, 0, p.height - 1);
        Walker s = new Walker(p, new PVector(x, y));
        stopped.add(s);
        ca.addWalker(s);
    }

    private void changeStickness(float factor) {
        Walker.stickness = PApplet.constrain(Walker.stickness * factor, 0.01f, 1f);
    }

    private void addLine(PApplet p, float x1, float y1, float x2, float y2) {
        float step = 2 * Walker.getRadius();
        int n = Math.max(1, (int) (PApplet.dist(x1, y1, x2, y2) / step));
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n;
            addSeed(p, PApplet.lerp(x1, x2, t), PApplet.lerp(y1, y2, t));
        }
    }

    private void buildShape(PApplet p, Shape shape) {
        float cx = p.width / 2;
        float cy = (p.height + toolBarHeight) / 2f;
        float s = PApplet.min(p.width, p.height - toolBarHeight) * 0.25f;
        float step = 2 * Walker.getRadius();

        switch (shape) {
            case POINT:
                addSeed(p, cx, cy);
                break;
            case LINE:
                addLine(p, cx - s, cy, cx + s, cy);
                break;
            case CIRCLE:
                int n = (int) (PApplet.TWO_PI * s /step);
                for (int i = 0; i < n; i++) {
                    float a = PApplet.TWO_PI * i / n;
                    addSeed(p, cx + s * PApplet.cos(a), cy + s * PApplet.sin(a));
                }   
                break;
            case SQUARE:
                addLine(p, cx - s, cy - s, cx + s, cy - s);
                addLine(p, cx + s, cy - s, cx + s, cy + s);
                addLine(p, cx + s, cy + s, cx - s, cy + s);
                addLine(p, cx - s, cy + s, cx - s, cy - s);
                break;
            case TRIANGLE: {
                float x1 = cx, y1 = cy - s;
                float x2 = cx + s, y2 = cy + s * 0.8f;
                float x3 = cx - s, y3 = cy + s * 0.8f;
                addLine(p, x1, y1, x2, y2);
                addLine(p, x2, y2, x3, y3);
                addLine(p, x3, y3, x1, y1);
                break;
            }
            case CROSS:
                addLine(p, cx - s, cy, cx + s, cy);        
                addLine(p, cx, cy - s, cx, cy + s);
                break;
        }
    }

    @Override
    public void draw(PApplet p, float dt) { 
        p.background(190);
        p.noStroke();

        if (!paused) {

            for (int step = 0; step < NUM_STEPS_PER_FRAME; step++) {
                for (int i = 0; i < wanderers.size(); i++) {
                    Walker w = wanderers.get(i);
                    w.wander(p);
                    w.updateState(p, ca);

                    if (w.getState() == State.STOPPED) {
                        stopped.add(w);
                        wanderers.set(i, new Walker(p));
                    }
                }       
            }
        }
        for (Walker w : stopped) w.display(p);
        for (Walker w : wanderers) w.display(p);

        drawToolbar(p);

        System.out.println("Stopped = " + Walker.num_stopped + " Wander = " + Walker.num_wanders + " Stickness: " + Walker.stickness);
    }

    private String[] getLabels() {
        Shape[] shapes = Shape.values();
        String[] labels = new String[shapes.length + 4];
        for (int i = 0; i < shapes.length; i++) {
            String n = shapes[i].name();
            labels[i] = n.charAt(0) + n.substring(1).toLowerCase();
        }
        labels[shapes.length] = paused ? "Resume" : "Pause";
        labels[shapes.length + 1] = "Restart";
        labels[shapes.length + 2] = "Stick -";
        labels[shapes.length + 3] = "Stick -";
        return labels;
    }

    private void drawToolbar(PApplet p) {
        p.fill(230);
        p.stroke(180);
        p.rect(0, 0, p.width, toolBarHeight);

        String[] labels = getLabels();
        int nShapes = Shape.values().length;

        int x = btnGap;
        for (int i = 0; i < labels.length; i++) {
            boolean active = (i < nShapes && Shape.values()[i] == currentShape) || (i == nShapes && paused);
            drawButton(p, x, labels[i], active);
            x += btnW + btnGap;
        }

        p.fill(0);
        p.noStroke();
        p.textAlign(PConstants.LEFT, PConstants.CENTER);
        p.textSize(11);
    }

    private void drawButton(PApplet p, int x, String label, boolean active) {
        p.fill(active ? p.color(255, 200, 80) : p.color(255));
        p.stroke(100);
        p.rect(x, 5, btnW, toolBarHeight - 10, 4);
        p.fill(0);
        p.noStroke();
        p.textAlign(PConstants.CENTER, PConstants.CENTER);
        p.textSize(12);
        p.text(label, x + btnW / 2, toolBarHeight / 2);
    }

    @Override
    public void mousePressed(PApplet p) {
        if (p.mouseY < toolBarHeight) {
            handleToolbarClick(p);
            return;
        }
        addSeed(p, p.mouseX, p.mouseY);
    }

    private void handleToolbarClick(PApplet p) {
        int nShapes = Shape.values().length;
        int x = btnGap;

        for (int i = 0; i < nShapes + 4; i++) {
            if (inButton(p, x)) {
                if (i< nShapes) restart(p, Shape.values()[i]);
                else if (i == nShapes) paused = !paused;
                else if (i == nShapes + 1) restart(p, currentShape);
                else if (i == nShapes + 2) changeStickness(0.5f);
                else changeStickness(2f);
                return;
            }
            x += btnW + btnGap;
        }
    }

    private boolean inButton(PApplet p, int x) {
        return p.mouseX >= x && p.mouseX <= x + btnW && p.mouseY >= 5 && p.mouseY <= toolBarHeight - 5;
    }

    @Override
    public void keyPressed(PApplet p) {
        if (p.key == PConstants.CODED) {
            if (p.keyCode == PConstants.UP) NUM_STEPS_PER_FRAME += 10;
            if (p.keyCode == PConstants.DOWN) NUM_STEPS_PER_FRAME = Math.max(1, NUM_STEPS_PER_FRAME - 10);
            if (p.keyCode == PConstants.LEFT) changeStickness(0.5f);
            if (p.keyCode == PConstants.RIGHT) changeStickness(2f);
            return;
        }
        if (p.key == ' ') paused = !paused;
        else if (p.key == 'r' || p.key == 'R') restart(p, currentShape);
    }

    @Override
    public void mouseReleased(PApplet p) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mouseReleased'");
    }

    @Override
    public void mouseDragged(PApplet p) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mouseDragged'");
    }

    
}
