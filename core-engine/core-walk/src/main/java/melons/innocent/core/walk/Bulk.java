package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;

/**
 * What a walker is to other things: a box as wide as it is. To what rolls or is thrown at it, and to what is round,
 * which it cannot step onto, it is the whole of itself, from its feet to its head. Against things with corners its
 * own way is barred as a box that begins a step above its feet: whatever is lower than a step is not in a walker's
 * way, since it steps onto it, so what it stands on never meets it and a ledge it can step up does not bar it.
 *
 * @param walker the walker
 */
public record Bulk(Walker walker) {

    /** The whole of it, from its feet to its head: what rolls or is thrown at it meets this, and what is round. */
    /** How wide the column under its middle is that it comes down on, in centimetres. */
    private static final double SOLE = 6;

    public Box whole() {
        return new Box(walker.wide(), walker.tall(), walker.wide());
    }

    /** Where the whole of it is, its feet at {@code feet} and facing {@code yaw} degrees. */
    public Placed stands(final Spot feet, final double yaw) {
        return new Placed(feet.plus(new Spot(0, walker.tall() / 2, 0)),
                new Turn(new Spot(0, 1, 0), Math.toRadians(yaw)));
    }

    /** The box its own way is barred as, against things with corners: from a step above its feet. */
    public Box box() {
        return new Box(walker.wide(), walker.tall() - walker.steps(), walker.wide());
    }

    /** Where that box is, the walker's feet at {@code feet} and facing {@code yaw} degrees. */
    public Placed placed(final Spot feet, final double yaw) {
        return new Placed(feet.plus(new Spot(0, walker.steps() + (walker.tall() - walker.steps()) / 2, 0)),
                new Turn(new Spot(0, 1, 0), Math.toRadians(yaw)));
    }

    /** Its legs, as a finer model of it has them: as wide as its feet stand and reach, from its feet to its hips. */
    public Box legs() {
        final double wide = walker.sizes().stance() + walker.sizes().foot();
        return new Box(wide, walker.sizes().hips(), wide);
    }

    /** Where its legs are, its feet at {@code feet} and facing {@code yaw} degrees. */
    public Placed legged(final Spot feet, final double yaw) {
        return new Placed(feet.plus(new Spot(0, walker.sizes().hips() / 2, 0)),
                new Turn(new Spot(0, 1, 0), Math.toRadians(yaw)));
    }

    /** Its trunk and head, as a finer model of it has them: the whole width of it, from its hips to its head. */
    public Box trunk() {
        return new Box(walker.wide(), walker.tall() - walker.sizes().hips(), walker.wide());
    }

    /**
     * What it comes down on, as a finer model of it has it: a narrow column under its middle, from its feet to
     * its hips. Only what this meets from below is landed on, so a walker whose legs' side overlaps the edge of a
     * thing is not stood on that edge with its middle over nothing.
     */
    public Box sole() {
        return new Box(SOLE, walker.sizes().hips(), SOLE);
    }

    /** What whatever its soles meet is said to have been met by, to tell it from what the rest of it meets. */
    public String soles() {
        return walker.name() + ": its soles";
    }

    /** Where its trunk is, its feet at {@code feet} and facing {@code yaw} degrees. */
    public Placed trunked(final Spot feet, final double yaw) {
        return new Placed(feet.plus(new Spot(0, (walker.tall() + walker.sizes().hips()) / 2, 0)),
                new Turn(new Spot(0, 1, 0), Math.toRadians(yaw)));
    }
}
