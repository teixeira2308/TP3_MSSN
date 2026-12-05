package dla;

import java.util.ArrayList;
import java.util.List;

import ca.Cell;
import ca.CellularAutomata;
import processing.core.PApplet;

public class Cell2 {
    private int row, col;
    private int state;
    private Cell2[] neighbors;
    private CellularAutomata2 ca;
    private List<Walker> walkers;

    public Cell2(CellularAutomata2 ca, int row, int col){
        this.ca = ca;
        this.row = row;
        this.col = col;
        this.state = 0;
        this.neighbors = null;
    }

    public void addWalker(Walker w) {
        if (walkers == null) walkers = new ArrayList<Walker>(2);
        walkers.add(w);
    }

    public List<Walker> getWalkers() {
        return walkers;
    }


    public void setNeighbors(Cell2[] neigh) {
        this.neighbors = neigh;
    }

    public Cell2[] getNeighbors() {
        return neighbors;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getState() {
        return state;
    }

    public int getRow() {return row;}
    public int getCol() {return col;}

    public void display(PApplet p) {
        p.fill(ca.getStateColors()[state]);
        p.rect(col*ca.getCellWidth(), row*ca.getCellHeight(), ca.getCellWidth(), ca.getCellHeight());
    }


}
