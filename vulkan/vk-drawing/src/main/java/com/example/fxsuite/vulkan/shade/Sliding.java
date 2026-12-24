package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Slid;

import java.util.function.ToDoubleFunction;

/**
 * The rule by which the points of a mesh that knows two heights for each slide between them, from where the point is
 * and what is told with each thing drawn: at one a point is where the mesh has it, at nothing it lies as high as it
 * would on some plainer form, and between them between. An expression, so the card works it out for each point as it
 * draws, with nothing of the mesh sent again, and Java works out the very same.
 */
public interface Sliding {

    /** How far a point has slid from its other height to its own, of one: past either end is that end. */
    Real mixed(Slid given);

    /** The same as Java works it out, {@code told} told: of a point from where it is from the spot the rule goes by. */
    default ToDoubleFunction<Vec3> worked(final Told told) {
        final Slid slid = new Slid();
        final Reckoning ready = new Reckoning(mixed(slid).held(0, 1).node().folded());
        return from -> ready.at(slid.sample(from, told.band(), told.across(), told.along()))[0];
    }

    /**
     * What is told with each thing drawn.
     *
     * @param band   three numbers of a band, which mean what the rule has them mean
     * @param across how much of a way on the level lies across the world, and
     * @param along  how much along it, for a rule that goes by one
     * @param moved  how far the eye is from the spot the rule goes by: nothing, where it goes by the eye itself
     */
    record Told(Vec3 band, double across, double along, Vec3 moved) {

        /** The same, by the eye itself. */
        public Told(final Vec3 band, final double across, final double along) {
            this(band, across, along, new Vec3(0, 0, 0));
        }
    }
}
