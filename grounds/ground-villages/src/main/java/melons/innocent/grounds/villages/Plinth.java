package melons.innocent.grounds.villages;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.index.Bounds;
import com.example.fxsuite.texture.materials.Materials;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * What a village house stands on, in the house's own frame, whose floor is at nothing: a block of stone a little lower
 * than the floor, reaching under the eaves all round as a walk, and steps down from it before the way in. The block
 * and the steps go down as far as the land is let fall under a house, and further, so the same ones suit every house of
 * a kind: as much of them is seen as the land leaves out, and the rest is in the ground.
 *
 * @param wide how far the house reaches from its middle across, either way
 * @param deep how far it reaches along
 */
record Plinth(double wide, double deep) {

    /** How much lower than the floor its top is, and how far it reaches round the house. */
    static final double UNDER = 12;
    static final double WALK = 60;
    /** The most the land may fall under a house, its steps among it, for the house to stand there. */
    static final double FALLS = 180;
    /** How far its foot is under its top. */
    private static final double DOWN = FALLS + 80;
    /** The steps: how many, how high and deep each is, and half how wide. */
    private static final int STEPS = 12;
    private static final double RISER = 15;
    private static final double TREAD = 30;
    private static final double HALF = 90;

    /** The block itself. */
    Bounds block() {
        return new Bounds(new Spot(-wide - WALK, -UNDER - DOWN, -deep - WALK), new Spot(wide + WALK, -UNDER, deep
                + WALK));
    }

    /** It and its steps, the highest first. */
    List<Bounds> blocks() {
        final List<Bounds> all = new ArrayList<>(List.of(block()));
        for (int step = 0; step < STEPS; step++) {
            final double from = deep + WALK + step * TREAD;
            all.add(new Bounds(new Spot(-HALF, -UNDER - DOWN, from), new Spot(HALF, -UNDER - (step + 1) * RISER, from
                    + TREAD)));
        }
        return all;
    }

    /**
     * How far before the middle of the house the steps that are seen of it end, where the land before it is as far
     * under its floor as {@code under} says, so far before the middle: the rest are in the ground.
     */
    double before(final DoubleUnaryOperator under) {
        for (int step = 0; step < STEPS; step++) {
            final double from = deep + WALK + step * TREAD;
            if (under.applyAsDouble(from + TREAD / 2) <= UNDER + (step + 1) * RISER) {
                return from;
            }
        }
        return deep + WALK + STEPS * TREAD;
    }

    Cover cover() {
        return new Cover(new Materials.Rubble());
    }
}
