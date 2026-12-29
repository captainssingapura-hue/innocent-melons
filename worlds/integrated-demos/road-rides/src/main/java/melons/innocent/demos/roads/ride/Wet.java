package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

import java.util.Optional;

/** Where water covers the land, so that nothing is set down there. */
interface Wet {

    /** Whether it does at a spot, in the world's centimetres. */
    boolean at(double across, double along);

    /** The water of a land as it lies. */
    record Of(Relief land) implements Wet {

        @Override
        public boolean at(final double across, final double along) {
            final Optional<Heights> heights = land.heights();
            return heights.isPresent() && heights.get().wet(across, along, land.natural(across, along), land.faces(
                    across, along).map(Spot::up).orElse(1.0));
        }
    }
}
