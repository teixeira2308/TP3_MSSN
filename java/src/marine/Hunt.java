package marine;

import aa.Behavior;
import aa.Boid;
import physics.Body;
import processing.core.PVector;

import java.util.List;

public class Hunt extends Behavior {
    public Hunt(float weight) {
        super(weight);
    }

    private Fish nearest(Boid me, List<Body> list, Fish current) {
        float bestD = current == null ? Float.MAX_VALUE : PVector.dist(current.getPos(), me.getPos());
        for (Body b : list) {
            Fish q = (Fish) b;
            if (!q.isAlive())
                continue;
            float d = PVector.dist(q.getPos(), me.getPos());
            if (d < bestD) {
                bestD = d;
                current = q;
            }
        }
        return current;
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Fish f = (Fish) me;
        if (f.preyEye == null || f.preyEye.getFarSight() == null || !f.isHungry())
            return new PVector();
        Fish best = nearest(me, f.preyEye.getFarSight(), null);
        best = nearest(me, f.preyEye.getNearSight(), best);
        if (best == null)
            return new PVector();
        PVector future = PVector.add(best.getPos(), PVector.mult(best.getVel(), me.getDNA().deltaTPursuit));
        return PVector.sub(future, me.getPos()).setMag(me.getDNA().maxSpeed);
    }
}
