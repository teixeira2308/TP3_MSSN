package marine;

import aa.Behavior;
import aa.Boid;
import physics.Body;
import processing.core.PVector;

import java.util.List;

public class Escape extends Behavior {
    public Escape(float weight) {
        super(weight);
    }

    private void accumulate(Boid me, List<Body> list, PVector sum) {
        for (Body b : list) {
            if (!((Fish) b).isAlive())
                continue;
            PVector away = PVector.sub(me.getPos(), b.getPos());
            float d = away.mag();
            if (d > 0) {
                float urgency = Math.max(0.2f, 1f - d / me.getDNA().visionDistance);
                sum.add(away.normalize().mult(urgency));
            }
        }
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Fish f = (Fish) me;
        PVector sum = new PVector();
        if (f.threatEye == null || f.threatEye.getFarSight() == null)
            return sum;
        accumulate(me, f.threatEye.getFarSight(), sum);
        accumulate(me, f.threatEye.getNearSight(), sum);
        if (sum.magSq() > 0)
            sum.setMag(me.getDNA().maxSpeed);
        return sum;
    }
}
