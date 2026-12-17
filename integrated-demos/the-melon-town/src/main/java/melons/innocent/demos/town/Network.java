package melons.innocent.demos.town;

import java.util.List;

/** A town's roads, and what else the ground between its buildings is laid with. */
interface Network {

    /** How far across the town is, in centimetres. */
    double cell();

    /** Every road there is, where it lies. */
    List<Roads.Way> ways();

    /** Its streets among them. */
    List<Roads.Way> streets();

    /** Its spiral ramps among them. */
    List<Roads.Way> spirals();
}
