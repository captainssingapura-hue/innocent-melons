package melons.innocent.core.rest;

import melons.innocent.core.step.Simulated;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Rolls;
import melons.innocent.physics.existences.Unmoving;

/**
 * A thing that keeps its shape, as the check and the simulators know it: its name, by which the world tells it from
 * every other; its shape; and how dense what it is made of is, in kilograms a cubic metre. Its mass, its middle of
 * mass and how hard it is to set turning are worked out from those, never said beside them: it is of one stuff all
 * through, so its middle of mass is the middle of its shape. Whether it rolls is its shape's kind's to say. It
 * never moves where its shape's kind never does, or where it is said to be fixed in place: a mound, a boulder set
 * in the ground, a ramp on its footings. Such a thing is of any shape, and is met as that shape is by whatever
 * comes against it.
 *
 * @param name  what the world calls it
 * @param shape its shape
 * @param dense how many kilograms a cubic metre of it weighs
 * @param fixed whether it is fixed in place, whatever its shape
 */
public record Rigid(String name, ShapeImpl<?> shape, double dense, boolean fixed) implements Simulated {

    public Rigid {
        if (name.isBlank()) {
            throw new IllegalArgumentException("a thing is called something");
        }
        if (!(dense > 0)) {
            throw new IllegalArgumentException(name + " is made of something that weighs: " + dense);
        }
    }

    /** Its mass, in kilograms. */
    public double kilograms() {
        return dense * shape.room();
    }

    /**
     * How hard it is to set turning about a line through its middle, the line {@code along} lying as said in the
     * thing's own frame and one long: in kilograms times centimetres squared.
     */
    public double turnsHard(final Spot along) {
        return shape.turnsHard(along, kilograms());
    }

    /** Whether it is of a shape that rolls. */
    public boolean rolls() {
        return shape.kind().answer(Rolls.class).isPresent();
    }

    /** Whether it is of a shape that never moves: always at rest, holding up what stands on it. */
    public boolean unmoving() {
        return fixed || shape.kind().answer(Unmoving.class).isPresent();
    }

    /** A thing free to move, unless its shape's kind never does. */
    public Rigid(final String name, final ShapeImpl<?> shape, final double dense) {
        this(name, shape, dense, false);
    }

    /** The same thing, fixed in place. */
    public Rigid anchored() {
        return new Rigid(name, shape, dense, true);
    }
}
