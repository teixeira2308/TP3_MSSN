package marine;

import aa.Behavior;
import aa.Boid;
import aa.Eye;
import physics.Body;
import processing.core.PVector;

public class AvoidRocks extends Behavior {
    public AvoidRocks(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Eye e = me.getEye();
        if (e == null || e.getFarSight() == null)
            return new PVector();
        Body nearest = null;
        float bestD = Float.MAX_VALUE;
        for (Body b : e.getFarSight()) {
            PVector r = PVector.sub(b.getPos(), me.getPos());
            if (PVector.dot(r, me.getVel()) <= 0) continue;
            float d = r.mag();
            if (d < bestD)
                bestD = d; nearest = b;

        }
        if (nearest == null)
            return new PVector();
        PVector r = PVector.sub(nearest.getPos(), me.getPos());
        PVector side = new PVector(me.getVel().y, -me.getVel().x);
        if (PVector.dot(side, r) > 0)
            side.mult(-1);
        return side.setMag(me.getDNA().maxSpeed);
    }
}
