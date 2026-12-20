package melons.innocent.grounds.works.earth;

import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Strip;

import java.util.List;

/** An earthwork's surface with its sides to it, as they are stated. */
record Sided(Earthwork work) {

    /** Its sides going up, as it is dug in. */
    Formed dug(final Strip bed) {
        final List<Double> along = bed.along();
        return new Formed(bed, work.left().dug(along), work.right().dug(along));
    }

    /** Its sides going down, as it is banked up. */
    Formed banked(final Strip bed) {
        final List<Double> along = bed.along();
        return new Formed(bed, work.left().banked(along), work.right().banked(along));
    }
}
