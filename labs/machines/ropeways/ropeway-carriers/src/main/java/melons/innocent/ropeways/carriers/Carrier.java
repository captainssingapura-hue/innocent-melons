package melons.innocent.ropeways.carriers;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Platform;

import java.util.List;

/**
 * What a ropeway carries people in, hung from its rope: of some kind the ropeways' own tree says, built as a platform
 * of parts from its grip downward, in the frame every carrier has ({@link Hung}).
 */
public interface Carrier {

    /** What kind of carrier it is: a leaf of the ropeways' tree. */
    Leaf<?> kind();

    /** It as it is built: its grip the root, every other part joined on down from it. */
    Platform platform();

    /** The middle of what its riders are on, the seat's top or the floor's, in its own frame. */
    Vec3 floor();

    /**
     * What of it is solid to whoever rides it or walks into it, as upright boxes in its own frame: each its least
     * corner and its most. Far fewer than its parts: what is stood on, sat against and walled in by.
     */
    List<Vec3[]> solids();

    /** Its places to sit, in its own frame: none, unless it says so. */
    default List<Seat> seats() {
        return List.of();
    }

    /** What closes it when its doors are shut, as boxes in its own frame: nothing, where it has no doors. */
    default List<Vec3[]> doors() {
        return List.of();
    }

    /** How far to either side of the rope its solids reach. */
    default double reaches() {
        return solids().stream().mapToDouble(box -> Math.max(Math.abs(box[0].x()), Math.abs(box[1].x()))).max()
                .orElse(0);
    }
}
