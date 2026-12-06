package marine;

import aa.Behavior;
import aa.Boid;
import processing.core.PVector;

public class SeekFood extends Behavior {
    private Terrain terrain;

    public SeekFood(float weight, Terrain terrain) {
        super(weight);
        this.terrain = terrain;
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        PVector food = terrain.nearestFood(me.getPos(), me.getDNA().visionDistance);
        if (food == null) return new PVector();
        return PVector.sub(food, me.getPos()).setMag(me.getDNA().maxSpeed);
    }
}
