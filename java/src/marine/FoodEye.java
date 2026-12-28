package marine;

import java.util.ArrayList;

import aa.Boid;
import aa.Eye;
import physics.Body;
import processing.core.PVector;

/** Eye para o plancton: o alvo e a celula de comida mais proxima, mantida ate ser comida. */
public class FoodEye extends Eye {
    private final Boid owner;
    private final Terrain terrain;

    public FoodEye(Boid me, Terrain terrain) {
        super(me, new ArrayList<Body>());
        this.owner = me;
        this.terrain = terrain;
        target = null;
    }

    public Body getTarget() {
        return target;
    }

    @Override
    public void look() {
        float range = owner.getDNA().visionDistance;
        if (target != null && (!terrain.isFood(target.getPos())
                || PVector.dist(target.getPos(), owner.getPos()) > 1.5f * range))
            target = null;
        if (target == null) {
            PVector cell = terrain.nearestFood(owner.getPos(), range);
            if (cell != null) target = new Body(cell);
        }
    }
}