package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Limits;

import java.util.Objects;

/**
 * What a road of one class keeps to, in numbers: the same questions answered for every road, whoever's standard it is
 * built to, so nothing that lays a road out asks whose it is.
 *
 * @param motion how it is driven
 * @param falls  how it rises and falls
 * @param built  what it is built of
 * @param room   the room it takes
 * @param limits how far off the ground it may stand and how much land it may take, each stated
 */
public record Rules(Motion motion, Falls falls, Built built, Room room, Limits limits) implements Scalar {

    public Rules {
        Objects.requireNonNull(motion, "motion");
        Objects.requireNonNull(falls, "falls");
        Objects.requireNonNull(built, "built");
        Objects.requireNonNull(room, "room");
        if (limits.bank().stated().isEmpty() || limits.cutting().stated().isEmpty()
                || limits.land().stated().isEmpty()) {
            throw new IllegalArgumentException("a standard leaves no limit open: " + limits);
        }
    }

    /** The same but for how it is driven. */
    public Rules with(final Motion motion) {
        return new Rules(motion, falls, built, room, limits);
    }

    /** The same but for how it rises and falls. */
    public Rules with(final Falls falls) {
        return new Rules(motion, falls, built, room, limits);
    }

    /** The same but for what it is built of. */
    public Rules with(final Built built) {
        return new Rules(motion, falls, built, room, limits);
    }

    /** The same but for the room it takes. */
    public Rules with(final Room room) {
        return new Rules(motion, falls, built, room, limits);
    }

    /** The same but for its limits. */
    public Rules with(final Limits limits) {
        return new Rules(motion, falls, built, room, limits);
    }
}
