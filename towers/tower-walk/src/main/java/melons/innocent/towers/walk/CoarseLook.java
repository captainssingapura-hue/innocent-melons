package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.index.Bounds;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The first look at what a flight meets, by boxes alone: the one box round a thing and all that is attached to it, and
 * only where that is met the boxes within it. A flight is kept out of every box, a way at a time, so it slides along
 * one; what is already in one goes where it will.
 */
final class CoarseLook implements Barred {

    /** How far round its feet a figure is taken to reach, and how high, in centimetres. */
    private static final double ROUND = 40;
    private static final double TALL = 190;

    /** A thing and what is attached to it: the one box round all of it, and the boxes within. */
    private record Held(Bounds round, List<Bounds> within) {
    }

    private final List<Held> things = new ArrayList<>();

    /** What it needs to be told of a thing. */
    Needs needs() {
        return new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel()));
    }

    /** That a thing stands there, it and what is attached to it inside {@code boxes}. */
    void stood(final List<Bounds> boxes) {
        things.add(new Held(boxes.stream().reduce(Bounds::and).orElseThrow(), List.copyOf(boxes)));
    }

    /** How many boxes it has in all. */
    int boxes() {
        return things.stream().mapToInt(one -> one.within().size()).sum();
    }

    private boolean meets(final Bounds box, final Vec3 feet) {
        return feet.x() + ROUND > box.least().across() && feet.x() - ROUND < box.most().across()
                && feet.y() + TALL > box.least().up() && feet.y() < box.most().up()
                && feet.z() + ROUND > box.least().along() && feet.z() - ROUND < box.most().along();
    }

    /** Whether a figure with its feet there meets anything: a thing's own box first, and only then what is within. */
    private boolean met(final Vec3 feet) {
        return things.stream().anyMatch(one -> meets(one.round(), feet) && one.within().stream().anyMatch(
                box -> meets(box, feet)));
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
