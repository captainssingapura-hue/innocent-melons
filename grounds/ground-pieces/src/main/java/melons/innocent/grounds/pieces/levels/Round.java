package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Slid;
import melons.innocent.core.index.Bounds;

/**
 * A circle round the eye, as the ground has it of a ball: how far off a point is counts how far it is over or under the
 * eye too, so land seen from high up is plain sooner than the same land seen from it.
 */
public record Round() implements Boundary {

    @Override
    public String name() {
        return "circle";
    }

    @Override
    public String said() {
        return "A circle round the eye, height counting";
    }

    @Override
    public Real mixed(final Slid given) {
        return new Ramp(given).share(new Direction(given.from().node()).length());
    }

    @Override
    public boolean reaches(final Bounds box, final Vec3 eye, final Vec3 ahead, final Band band) {
        final Near near = new Near(box, eye);
        return Math.hypot(Math.hypot(near.across(), near.up()), near.along()) < band.ends();
    }
}
