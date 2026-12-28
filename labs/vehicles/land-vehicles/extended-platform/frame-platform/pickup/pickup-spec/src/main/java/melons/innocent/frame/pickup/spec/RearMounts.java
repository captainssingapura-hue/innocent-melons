package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.spec.Mount;

import java.util.List;

/** What a rear axle is carried by, of whichever kind it is. */
public sealed interface RearMounts permits IndependentMounts, LeafMounts {

    /** Where each meets the rail. */
    List<Mount> mounts();

    /** What leaf springs are carried by; refused if this is for another kind of axle. */
    default LeafMounts leaves() {
        throw new IllegalArgumentException("a frame made for another rear axle, not for leaf springs");
    }
}
