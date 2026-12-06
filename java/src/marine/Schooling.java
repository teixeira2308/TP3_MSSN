package marine;

import aa.Behavior;
import aa.Boid;
import aa.Eye;
import physics.Body;
import processing.core.PVector;

import java.util.List;

public class Schooling extends Behavior {
    private static float W_SEP = 1.5f, W_ALI = 1f, W_COH = 1f;

    public Schooling(float weight) {
        super(weight);
    }

    private PVector unit(PVector v) {
        PVector u = v.copy();
        if (u.magSq() > 0)
            u.normalize();
        return u;
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Fish f = (Fish) me;
        Eye eye = f.mateEye;
        if (eye == null || eye.getFarSight() == null)
            return new PVector();
        List<Body> far = eye.getFarSight();
        List<Body> near = eye.getNearSight();
        if (far.isEmpty() && near.isEmpty())
            return new PVector();
        PVector sep = new PVector();
        for (Body b : near) {
            PVector r = PVector.sub(me.getPos(), b.getPos());
            float d = r.mag();
            if (d > 0)
                sep.add(r.div(d*d));

        }
        PVector ali = new PVector();
        PVector coh = new PVector();
        if (!far.isEmpty()) {
            PVector center = new PVector();
            for (Body b : far) {
                ali.add(b.getVel());
                center.add(b.getPos());
            }
            center.div(far.size());
            coh = PVector.sub(center,me.getPos());
        }
        PVector vd = unit(sep).mult(W_SEP);
        vd.add(unit(ali).mult(W_ALI));
        vd.add(unit(coh).mult(W_COH));
        if (vd.magSq() == 0)
            return vd;
        return vd.setMag(me.getDNA().maxSpeed);
    }
}
