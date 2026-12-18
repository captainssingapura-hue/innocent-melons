package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The first, coarse look at what a flight meets: by the boxes of the things that stand about and nothing else of
 * them. A flight is kept out of every box, a way at a time, so it slides along one; what is already in one goes where
 * it will.
 */
final class CoarseLook implements Barred {

    /** How far round its feet a figure is taken to reach, and how high, in centimetres. */
    private static final double ROUND = 40;
    private static final double TALL = 190;

    private final List<Bounds> boxes = new ArrayList<>();

    /** What it needs to be told of a thing. */
    Needs needs() {
        return new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel()));
    }

    /** That a thing of those boxes stands so far across and along. */
    void stood(final Boxes of, final double across, final double along) {
        final Spot by = new Spot(across, 0, along);
        of.all().forEach(box -> boxes.add(new Bounds(box.least().plus(by), box.most().plus(by))));
    }

    /** How many boxes it looks at. */
    int boxes() {
        return boxes.size();
    }

    private boolean met(final Vec3 feet) {
        return boxes.stream().anyMatch(box -> feet.x() + ROUND > box.least().across()
                && feet.x() - ROUND < box.most().across() && feet.y() + TALL > box.least().up()
                && feet.y() < box.most().up() && feet.z() + ROUND > box.least().along()
                && feet.z() - ROUND < box.most().along());
    }

    @Override
    public Vec3 allowed(final Vec3 from, final Vec3 to) {
        if (met(from)) {
            return to;
        }
        Vec3 now = from;
        final List<Vec3> steps = List.of(new Vec3(to.x() - from.x(), 0, 0), new Vec3(0, to.y() - from.y(), 0),
                new Vec3(0, 0, to.z() - from.z()));
        for (final Vec3 step : steps) {
            if (!met(now.plus(step))) {
                now = now.plus(step);
            }
        }
        return now;
    }
}
