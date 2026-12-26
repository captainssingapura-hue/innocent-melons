package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A box that may be turned any way: a box of some frame, and how that frame lies in the world. It is what is asked
 * about, the space a body fills or will go through; and it is where a thing's bounds truly are, with none of the room
 * an upright box round a turned one would add.
 *
 * @param box    the box, upright in its own frame
 * @param stands how that frame lies in the world
 */
public record Place(Bounds box, Frame stands) {

    /** An upright box of the world. */
    public Place(final Bounds box) {
        this(box, new Frame());
    }

    /** A single spot of the world. */
    public Place(final Spot spot) {
        this(new Bounds(spot, spot));
    }

    /** Its middle, in the world. */
    public Spot middle() {
        return stands.outward(box.middle());
    }

    /** Half of how far it reaches each way, in its own frame. */
    Spot half() {
        return box.most().minus(box.least()).times(0.5);
    }

    /** Its eight corners in the world: the corner's number says, a bit for each way, whether it is the most there. */
    List<Spot> corners() {
        final Spot least = box.least();
        final Spot most = box.most();
        return IntStream.range(0, 8).mapToObj(corner -> stands.outward(new Spot(
                (corner & 1) == 0 ? least.across() : most.across(), (corner & 2) == 0 ? least.up() : most.up(),
                (corner & 4) == 0 ? least.along() : most.along()))).toList();
    }

    /** The upright box of the world round it. */
    public Bounds round() {
        return corners().stream().map(corner -> new Bounds(corner, corner)).reduce(Bounds::and).orElseThrow();
    }

    /** How far {@code spot} is from it, straight; nothing, within it. */
    public double from(final Spot spot) {
        final Spot in = stands.inward(spot);
        final Spot nearest = new Spot(Math.clamp(in.across(), box.least().across(), box.most().across()),
                Math.clamp(in.up(), box.least().up(), box.most().up()),
                Math.clamp(in.along(), box.least().along(), box.most().along()));
        return in.minus(nearest).length();
    }
}
