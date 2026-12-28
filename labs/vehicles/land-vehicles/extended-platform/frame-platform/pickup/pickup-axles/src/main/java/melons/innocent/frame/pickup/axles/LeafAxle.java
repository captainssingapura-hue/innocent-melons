package melons.innocent.frame.pickup.axles;

import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.Held;
import melons.innocent.frame.axles.Housing;

import java.util.Optional;

/**
 * How big a live axle on leaf springs is, all of it: what the parts it is made of are shaped to, whichever pickup or
 * truck it is under. Where the frame holds it is said apart, by {@link OverAxle}.
 *
 * @param ends    what is at its ends
 * @param housing its housing
 * @param drive   its gears and its shafts; none, and they are not drawn and the housing is solid
 * @param pack    its springs, each as long ahead as reaches what holds it
 * @param held    what clamps them and what they swing on
 * @param damper  its dampers
 * @param foot    how far under the axle's middle its dampers' feet are
 * @param behind  how far behind it they are; ahead of it, less than nought
 * @param free    how far up it goes before it meets its stops
 * @param stop    how far round those are
 */
record LeafAxle(WheelEndSize ends, Housing housing, Optional<FullFloat> drive, LeafSpring pack, Held held,
                DamperSize damper, double foot, double behind, double free, double stop) {

    /** The light pickup's. */
    LeafAxle() {
        this(new WheelEndSize(), new Housing(), Optional.empty(), new LeafSpring(), new Held(), new DamperSize(), 6,
                10, 8, 3.2);
    }
}
