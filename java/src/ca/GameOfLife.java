package ca;

import processing.core.PApplet;
import processing.core.PConstants;
import setup.IProcessing;
import tools.SubPlot;

public class GameOfLife implements IProcessing {
    private int nrows = 100;
    private int ncols = 100;
    private int nStates = 2;
    private int radiusNeigh = 1;
    private CellularAutomata ca;
    private Cell[][] grid;
    private SubPlot plt;
    private double[] window = {0, 10, 0, 10};
    private float[] viewport = {0.3f, 0.3f, 0.5f, 0.6f};
    private float timeSinceUpdate = 0;
    private float updateInterval = .1f;

    private boolean paused = false;
    private boolean highLife = false;

    private int toolBarHeight = 40;
    private int btnW = 110;
    private int btnGap = 10;

    @Override 
    public void setup(PApplet p) {
        plt = new SubPlot(window, viewport, p.width, p.height);
        ca = new CellularAutomata(p, plt, nrows, ncols, nStates, radiusNeigh);
        //ca.initRandom();
        int[] colors = ca.getStateColors();
        colors[0] = p.color(0);
        colors[1] = p.color(255);  

        grid = new Cell[nrows][ncols];
        float cellWidth = ca.cellWidth;
        float cellHeight = ca.cellHeight;
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                grid[i][j] = ca.pixel2Cell(j* cellWidth, i * cellHeight);
            }
        }
    }

    @Override
    public void draw(PApplet p, float dt) {
        ca.display(p);

        if (!paused) {
            timeSinceUpdate += dt;
            if (timeSinceUpdate >= updateInterval) {
                update();
                timeSinceUpdate = 0;
            }
        }
        drawToolbar(p);
    }


    private void drawToolbar(PApplet p) {
        p.fill(230);
        p.stroke(180);
        p.rect(0, 0, p.width, toolBarHeight);

        int x = btnGap;
        drawButton(p, x, "Random Fill");
        x += btnW + btnGap;
        drawButton(p, x, paused ? "Resume" : "Pause");
        x += btnW + btnGap;
        drawButton(p, x, "Clear");
        x += btnW + btnGap;
        drawButton(p, x, highLife ? "Mode: HighLife" : "Mode: Life");
        x += btnW + btnGap;
    }

    private void drawButton(PApplet p, int x, String label) {
        p.fill(255);
        p.stroke(100);
        p.rect(x, 5, btnW, toolBarHeight -10, 4);
        p.fill(0);
        p.noStroke();
        p.textAlign(PConstants.CENTER, PConstants.CENTER);
        p.textSize(12);
        p.text(label, x + btnW / 2, toolBarHeight / 2);
    }

    private void update() {
        int[][] nextStates = new int[nrows][ncols];

        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j <ncols; j++) {
                Cell c = grid[i][j];
                int alive = countAliveNeighbors(c);
                int current = c.getState();

                if (current == 1) {
                    if (alive == 2 || alive == 3) {
                        nextStates[i][j] = 1;
                    } else {
                        nextStates[i][j] = 0;
                    }
                } else {
                    if (alive == 3 || (highLife && alive == 6)) {
                        nextStates[i][j] = 1;
                    } else {
                        nextStates[i][j] = 0;
                    }
                }
            }
        }

        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                grid[i][j].setState(nextStates[i][j]);
            }
        }
    }

    private int countAliveNeighbors(Cell c) {
        int count = 0;

        for (Cell n : c.getNeighbors()) {
            if (n != c && n.getState() == 1) {
                count++;
            }
        }
        return count;
    }

    private void randomize() {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                grid[i][j].setState(Math.random() < 0.3 ? 1 : 0);
            }
        }
    }

    private void clear() {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                grid[i][j].setState(0);
            }
        }
    }

    @Override
    public void mousePressed(PApplet p) {
        if (p.mouseY < toolBarHeight) {
            handleToolbarClick(p);
            return;
        }
        Cell cell = ca.pixel2Cell(p.mouseX, p.mouseY);
        cell.setState((cell.getState() + 1) % nStates);
    }

    private void handleToolbarClick(PApplet p) {
        int x = btnGap;
        if (inButton(p, x)) {randomize(); return;}
        x += btnW + btnGap;
        if (inButton(p, x)) {paused = !paused; return;}
        x += btnW + btnGap;
        if (inButton(p, x)) {clear(); return;}
        x += btnW + btnGap;
        if (inButton(p, x)) {highLife = !highLife; System.out.println("HighLife!"); return;}
    }

    private boolean inButton(PApplet p, int x) {
        return p.mouseX >= x && p.mouseX <= x + btnW && p.mouseY >= 5 && p.mouseY <= toolBarHeight - 5;
    }

    @Override
    public void keyPressed(PApplet p) {
        if (p.key == ' ') paused = !paused;
    }

    @Override
    public void mouseReleased(PApplet p) {
    }

    @Override
    public void mouseDragged(PApplet p) {
    }

}
