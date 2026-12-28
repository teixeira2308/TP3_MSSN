package marine;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import ecosystem.WorldConstants;
import processing.core.PApplet;
import setup.IProcessing;
import tools.SubPlot;
import tools.TimeGraph;

/** Teclas: r = reiniciar | p = pausa | s = gravar resultados.csv (tambem grava sozinho a cada 30 s). */
public class MarineApp implements IProcessing {
    private static float GRAPH_DURATION = 120;
    private static float AUTOSAVE_INTERVAL = 30;
    private static float[] viewport1 = {.71f, .75f, .28f, .21f};
    private static float[] viewport2 = {.71f, .51f, .28f, .21f};
    private static float[] viewport3 = {.71f, .27f, .28f, .21f};
    private static float[] viewport4 = {.71f, .03f, .28f, .21f};

    private SubPlot plt;
    private MarineWorld world;
    private TimeGraph gSardine, gPred, gFood, gSpeed;
    private float timer, nextSample, nextAutosave, graphT0;
    private boolean paused = false;

    private int cSardine, cTuna, cShark, cFood;

    private List<Sample> samples = new ArrayList<Sample>();

    @Override
    public void setup(PApplet p) {
        cSardine = p.color(200, 170, 0);
        cTuna = p.color(255, 110, 0);
        cShark = p.color(90, 90, 120);
        cFood = p.color(30, 150, 110);
        plt = new SubPlot(MarineConstants.WINDOW, MarineConstants.VIEWPORT, p.width, p.height);
        restart(p);
    }

    private void restart(PApplet p) {
        p.background(20);
        world = new MarineWorld(p, plt);
        timer = 0;
        nextSample = 0;
        nextAutosave = AUTOSAVE_INTERVAL;
        samples.clear();
        newGraphs(p, 0);
    }

    private void newGraphs(PApplet p, float t0) {
        graphT0 = t0;
        float t1 = t0 + GRAPH_DURATION;
        int maxFood = WorldConstants.NROWS * WorldConstants.NCOLS;
        SubPlot plt1 = new SubPlot(new double[]{t0, t1, 0, 450}, viewport1, p.width, p.height);
        SubPlot plt2 = new SubPlot(new double[]{t0, t1, 0, 60}, viewport2, p.width, p.height);
        SubPlot plt3 = new SubPlot(new double[]{t0, t1, 0, maxFood}, viewport3, p.width, p.height);
        SubPlot plt4 = new SubPlot(new double[]{t0, t1, 0, 4}, viewport4, p.width, p.height);

        gSardine = new TimeGraph(p, plt1, cSardine, MarineConstants.SARDINE_INI);
        gPred = new TimeGraph(p, plt2, new int[]{cTuna, cShark}, MarineConstants.TUNA_INI);
        gFood = new TimeGraph(p, plt3, cFood, world.getFoodCount());
        gSpeed = new TimeGraph(p, plt4, new int[]{cSardine, cTuna, cShark}, 1f);

        title(p, plt1, "Sardinhas (n)", cSardine);
        title(p, plt2, "Atuns (laranja) / Tubaroes (cinzento) (n)", cTuna);
        title(p, plt3, "Plancton: celulas com comida (stock)", cFood);
        title(p, plt4, "Gene velocidade maxima media", cSardine);
    }

    private void title(PApplet p, SubPlot plt, String s, int c) {
        float[] bb = plt.getBoundingBox();
        p.pushStyle();
        p.noStroke();
        p.fill(20);
        p.rect(bb[0], bb[1] - 18, bb[2], 16);
        p.fill(255);
        p.textSize(12);
        p.textAlign(PApplet.LEFT, PApplet.BOTTOM);
        p.text(s, bb[0], bb[1] - 3);
        p.popStyle();
    }

    @Override
    public void draw(PApplet p, float dt) {
        if (!paused) {
            dt = Math.min(dt, 0.05f);
            timer += dt;
            world.update(dt);
        }
        world.display(p, plt);
        clearMargin(p);
        hud(p);

        if (!paused && timer >= nextSample) {
            sample(p);
            nextSample += 1f;
        }
        if (!paused && timer >= nextAutosave) {
            saveSamples(p);
            nextAutosave += AUTOSAVE_INTERVAL;
        }
    }

    private void sample(PApplet p) {
        Sample smp = new Sample(timer, world.getSardines(), world.getTunas(), world.getSharks(),
                world.getFoodCount());
        samples.add(smp);
        if (timer > graphT0 + GRAPH_DURATION) newGraphs(p, timer);

        gSardine.plot(timer, smp.getNumSardines());
        gPred.plot(timer, smp.getNumTunas(), 0);
        gPred.plot(timer, smp.getNumSharks(), 1);
        gFood.plot(timer, smp.getFood());
        gSpeed.plot(timer, smp.getSpeedSardines(), 0);
        gSpeed.plot(timer, smp.getSpeedTunas(), 1);
        gSpeed.plot(timer, smp.getSpeedSharks(), 2);
    }

    /** Apaga a faixa entre o mundo e os graficos, onde as pontas dos peixes ficavam desenhadas. */
    private void clearMargin(PApplet p) {
        float[] bb = plt.getBoundingBox();
        float edge = bb[0] + bb[2];
        p.pushStyle();
        p.noStroke();
        p.fill(20);
        p.rect(edge, 0, p.width * viewport1[0] - edge, p.height);
        p.popStyle();
    }

    private void hud(PApplet p) {
        p.pushStyle();
        p.noStroke();
        p.fill(0, 150);
        p.rect(0, 0, 560, 26);
        p.fill(255);
        p.textSize(14);
        p.textAlign(PApplet.LEFT, PApplet.CENTER);
        p.text(String.format("t=%ds   Sardinhas=%d   Atuns=%d   Tubaroes=%d   Plancton=%d%s",
                        (int) timer, world.getSardines().size(), world.getTunas().size(),
                        world.getSharks().size(), world.getFoodCount(), paused ? "  [PAUSA]" : ""),
                8, 13);
        p.popStyle();
    }

    private void saveSamples(PApplet p) {
        PrintWriter out = p.createWriter("resultados.csv");
        out.println(Sample.CSV_HEADER);
        for (Sample smp : samples)
            out.println(smp.toCSV());
        out.flush();
        out.close();
        System.out.println("Gravado resultados.csv (" + samples.size() + " linhas)");
    }

    @Override
    public void keyPressed(PApplet p) {
        if (p.key == 'r') restart(p);
        if (p.key == 'p') paused = !paused;
        if (p.key == 's') saveSamples(p);
    }

    @Override
    public void mousePressed(PApplet parent) {

    }

    @Override
    public void mouseReleased(PApplet p) {

    }

    @Override
    public void mouseDragged(PApplet p) {

    }
}