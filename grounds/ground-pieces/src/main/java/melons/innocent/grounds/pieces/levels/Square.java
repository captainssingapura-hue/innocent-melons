package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Slid;
import melons.innocent.core.index.Bounds;

/**
 * A square round the eye, its sides lying as the sides of the land's blocks do: how far off a point is, is how far
 * across or how far along, whichever is more. How high the eye is counts for nothing. It moves as the eye does and not
 * from block to block, or whole rows of land would change at once.
 */
public record Square() implements Boundary {

    @Override
    public String name() {
        return "square";
    }

    @Override
    public String said() {
        return "A square, its sides along the blocks'";
    }

    @Override
    public Real mixed(final Slid given) {
        final Real across = given.from().across();
        final Real along = given.from().along();
        final Real wide = across.most(across.times(-1));
        return new Ramp(given).share(wide.most(along.most(along.times(-1))));
    }

    @Override
    public boolean reaches(final Bounds box, final Vec3 eye, final Vec3 ahead, final Band band) {
        final Near near = new Near(box, eye);
        return Math.max(near.across(), near.along()) < band.ends();
    }
}
