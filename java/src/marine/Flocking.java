package marine;

import aa.Align;
import aa.Behavior;
import aa.Boid;
import aa.Cohesion;
import aa.Separate;
import processing.core.PVector;

/** Cardume: combina os tres comportamentos de Boids do professor (separacao, alinhamento, coesao). */
public class Flocking extends Behavior {
    private final Separate separate = new Separate(1.5f);
    private final Align align = new Align(1f);
    private final Cohesion cohesion = new Cohesion(1f);

    public Flocking(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        float sum = separate.getWeight() + align.getWeight() + cohesion.getWeight();
        PVector vd = new PVector();
        vd.add(separate.getDesiredVelocity(me).mult(separate.getWeight() / sum));
        vd.add(align.getDesiredVelocity(me).mult(align.getWeight() / sum));
        vd.add(cohesion.getDesiredVelocity(me).mult(cohesion.getWeight() / sum));
        return vd;
    }
}