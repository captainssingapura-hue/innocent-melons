package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.shade.Sliding;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;

/**
 * The shape of the ground round the eye that is drawn as finely as it is made: where a point is from the eye, and the
 * band told, it says how much of its own height the point has and how much of the plainer level's. It asks nothing but
 * that, so the land is the same from one place each time it is come to; unless the shape goes by which way the eye
 * looks, and then turning changes the land too. To try another, a class and a line in {@link Boundaries}.
 */
public interface Boundary extends Sliding {

    /** What it is called where a run is told of it: one word. */
    String name();

    /** What it is called where it is chosen. */
    String said();

    /**
     * Whether any land within {@code box} may be drawn as anything but the plainer level, seen from {@code eye} by
     * whoever looks {@code ahead}: where none is, the plainer level itself is drawn there. It may say yes wrongly,
     * which costs triangles, and never no.
     */
    boolean reaches(Bounds box, Vec3 eye, Vec3 ahead, Band band);
}
