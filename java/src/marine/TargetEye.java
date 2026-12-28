package marine;

import java.util.List;

import aa.Boid;
import aa.Eye;
import physics.Body;
import processing.core.PVector;

/**
 * Eye que, alem de ver, escolhe um alvo: o animal vivo mais proximo dentro do campo de visao.
 * O alvo mantem-se enquanto continuar visivel, para o animal nao trocar de alvo a cada frame.
 * Assim os comportamentos do professor (Pursuit, Evade...) funcionam sobre 'eye.target'.
 */
public class TargetEye extends Eye {
    private final Boid owner;

    public TargetEye(Boid me, List<Body> bodies) {
        super(me, bodies);
        owner = me;
        target = null;                       // so ha alvo quando algo estiver visivel
    }

    public Body getTarget() {
        return target;
    }

    @Override
    public void look() {
        super.look();
        if (target != null && !isVisible(target))
            target = null;
        if (target == null) {
            target = nearest(getFarSight(), null);
            target = nearest(getNearSight(), target);
        }
    }

    private boolean isVisible(Body b) {
        return ((Fish) b).isAlive() && (getFarSight().contains(b) || getNearSight().contains(b));
    }

    private Body nearest(List<Body> list, Body current) {
        float best = current == null ? Float.MAX_VALUE : PVector.dist(current.getPos(), owner.getPos());
        for (Body b : list) {
            if (!((Fish) b).isAlive())
                continue;
            float d = PVector.dist(b.getPos(), owner.getPos());
            if (d < best) {
                best = d;
                current = b;
            }
        }
        return current;
    }
}