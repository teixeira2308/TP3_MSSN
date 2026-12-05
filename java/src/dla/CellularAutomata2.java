package dla;

import dla.Cell2;
import processing.core.PApplet;

public class CellularAutomata2 {
    private int nrows;
    private int ncols;
    private int nStates;
    private int radiusNeigh;
    private Cell2[][] cells;
    private int[] colors;
    private int cellWidth, cellHeight;

    public CellularAutomata2(PApplet p, int nrows, int ncols, int nStates, int radiusNeigh) {
        this.nrows = nrows;
        this.ncols = ncols;
        this.nStates = nStates;
        this.radiusNeigh = radiusNeigh;
        cells = new Cell2[nrows][ncols];
        colors = new int[nStates];
        cellWidth = p.width/ncols;
        cellHeight = p.height/nrows;
        createCells();
        setStateColors(p);
    }

    public CellularAutomata2(PApplet p, int cellWidth, int cellHeight) {
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;

        this.ncols = p.width / cellWidth;
        this.nrows = p.height / cellHeight;

        this.nStates = 1;
        this.radiusNeigh = 1;
        cells = new Cell2[nrows][ncols];
        colors = new int[nStates];

        createCells();
        setStateColors(p);
    }


    public Cell2 getCell(int row, int col) {
        return cells[row][col];
    }

    public void addWalker(Walker w) {
        pixel2Cell(w.getPos().x, w.getPos().y).addWalker(w);
    }

    public int getCellWidth() {
        return cellWidth;
    }

    public int getCellHeight() {
        return cellHeight;
    }

    public void setStateColors(PApplet p) {
        for (int i = 0; i  < nStates; i++) {
            colors[i] = p.color(p.random(255), p.random(255), p.random(255));
            
        }
    }

    public int[] getStateColors() {
        return colors;
    }

    private void createCells() {
        for(int i=0; i<nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j] = new Cell2(this, i, j);
            }
        }
        setMooreNeighbors();
    }

    public void initRandom() {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j].setState((int) ((nStates-1)*Math.random()));
            }
        }
    }

    public Cell2 pixel2Cell(int x, int y) {
        int row = y / cellHeight;
        int col = x / cellWidth;
        if (row >= nrows) row = nrows - 1;
        if (col >= ncols) col = ncols - 1;
        return cells[row][col];
    }

    public Cell2 pixel2Cell(float x, float y) {
        int row = (int) (y / cellHeight);
        int col = (int) (x / cellWidth);
        if (row < 0) row = 0;
        if (row >= nrows) row = nrows - 1;
        if (col < 0) col = 0;
        if (col >= ncols) col = ncols - 1;
        return cells[row][col];
    }

    public int getNRows() {
        return nrows;
    }

    public int getNCols() {
        return ncols;
    }

    private void setMooreNeighbors() {
        int NN = (int) Math.pow(2*radiusNeigh+1, 2);
        for(int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                Cell2[] neigh = new Cell2[NN];
                int n = 0;
                for (int ii = -radiusNeigh; ii <= radiusNeigh; ii++) {
                    int row = (i + ii + nrows) % nrows;
                    for (int jj=-radiusNeigh; jj <= radiusNeigh; jj++) {
                        int col = (j + jj + ncols) % ncols;
                        neigh[n++] = cells[row][col];
                    }
                }
                cells[i][j].setNeighbors(neigh);
            }
        }
    }

    public void display (PApplet p) {
        for (int i = 0; i <nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j].display(p);
            }
        }
    }
}
