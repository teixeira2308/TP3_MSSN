package marine;

import java.util.ArrayList;
import java.util.List;

import physics.Body;
import processing.core.PApplet;
import processing.core.PVector;
import tools.SubPlot;

public class Terrain extends ecosystem.Terrain {
    private final SubPlot plt;

    public Terrain(PApplet p, SubPlot plt) {
        super(p, plt);
        this.plt = plt;
    }

    public void initSea(double[] pmf) {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                double r = Math.random(), acc = 0;
                int s = pmf.length - 1;
                for (int k = 0; k < pmf.length; k++) {
                    acc += pmf[k];
                    if (r < acc) {
                        s = k;
                        break;
                    }
                }
                cells[i][j].setState(s);
            }
        }
    }

    public PVector cellCenter(int row, int col) {
        double[] w = plt.getWorldCoord(xmin + (col + 0.5f) * cellWidth, ymin + (row + 0.5f) * cellHeight);
        return new PVector((float) w[0], (float) w[1]);
    }

    @Override
    public List<Body> getObstacles() {
        List<Body> bodies = new ArrayList<Body>();
        for (int i = 0; i < nrows; i++)
            for (int j = 0; j < ncols; j++)
                if (cells[i][j].getState() == MarineConstants.ROCK)
                    bodies.add(new Body(cellCenter(i, j)));
        return bodies;
    }

    public boolean isFood(PVector p) {
        return world2Cell(p.x, p.y).getState() == MarineConstants.FOOD;
    }

    public int countState(int state) {
        int n = 0;
        for (int i = 0; i < nrows; i++)
            for (int j = 0; j < ncols; j++)
                if (cells[i][j].getState() == state)
                    n++;
        return n;
    }

    public PVector nearestFood(PVector pos, float range) {
        float[] c = plt.getPixelCoord(pos.x, pos.y);
        float[] rp = plt.getDimInPixel(range, range);
        int row0 = (int) ((c[1] - ymin) / cellHeight);
        int col0 = (int) ((c[0] - xmin) / cellWidth);
        int dc = (int) Math.ceil(Math.abs(rp[0]) / cellWidth);
        int dr = (int) Math.ceil(Math.abs(rp[1]) / cellHeight);
        PVector best = null;
        float bestD = range;
        for (int i = Math.max(0, row0 - dr); i <= Math.min(nrows - 1, row0 + dr); i++) {
            for (int j = Math.max(0, col0 - dc); j <= Math.min(ncols - 1, col0 + dc); j++) {
                if (cells[i][j].getState() != MarineConstants.FOOD)
                    continue;
                PVector ctr = cellCenter(i, j);
                float d = PVector.dist(ctr, pos);
                if (d < bestD) {
                    bestD = d;
                    best = ctr;
                }
            }
        }
        return best;
    }
}