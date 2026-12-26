package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;

/** A ladder frame of any kind, said as figures: what can be changed on all alike is how thick their steel is. */
public sealed interface LadderFrame permits PickupFrame, TruckFrame, ContainerTrailerFrame {

    /** How thick each kind of part's steel is. */
    Thicknesses thick();

    /** The same, {@code part} {@code centimetres} thick: as wide and as deep outside, so only its walls change. */
    LadderFrame thickened(Leaf<?> part, double centimetres);
}
