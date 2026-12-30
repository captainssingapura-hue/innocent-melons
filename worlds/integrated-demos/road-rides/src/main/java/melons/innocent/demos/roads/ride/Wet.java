package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/** Where water covers the land, so that nothing is set down there, and how high it stands. */
interface Wet {

    /** Whether it does at a spot, in the world's centimetres. */
    boolean at(double across, double along);

    /** How high the top of still water is there, in centimetres: nothing, where none is known of. */
    default OptionalDouble top(final double across, final double along) {
        return OptionalDouble.empty();
    }

    /**
     * The water of a land as it lies.
     *
     * @param land  the land
     * @param pools each lake and pool in it
     */
    record Of(Relief land, List<Pool> pools) implements Wet {

        /** That of {@code land}, its lakes looked for once. */
        Of(final Relief land) {
            this(land, new Still(land).pools().stream().map(Pool::new).toList());
        }

        @Override
        public boolean at(final double across, final double along) {
            final Optional<Heights> heights = land.heights();
            return heights.isPresent() && heights.get().wet(across, along, land.natural(across, along), land.faces(
                    across, along).map(Spot::up).orElse(1.0));
        }

        @Override
        public OptionalDouble top(final double across, final double along) {
            final List<Pool> round = pools.stream().filter(pool -> pool.round(across, along)).toList();
            if (round.isEmpty()) {
                return OptionalDouble.empty();
            }
            final double high = land.high(across, along);
            return round.stream().mapToDouble(Pool::level).filter(level -> level > high && held(across, along)).max();
        }

        /** Whether a lake's shore, or a pool's side, is round a spot. */
        private boolean held(final double across, final double along) {
            return land.heights().flatMap(Heights::lakes).filter(lakes -> lakes.holds(across, along, 0)).isPresent()
                    || land.pads().stream().anyMatch(pad -> pad.stands().isPresent() && pad.holds(across, along));
        }
    }

    /** A lake or a pool: the least and the most of it across and along, and how high its water stands. */
    record Pool(Spot least, Spot most, double level) {

        Pool(final Still.Lying water) {
            this(water.pieces().stream().flatMap(piece -> piece.corners().stream()).toList(), water.middle());
        }

        private Pool(final List<Spot> corners, final Spot middle) {
            this(corners.stream().reduce(middle, (one, other) -> new Spot(Math.min(one.across(), other.across()), 0,
                    Math.min(one.along(), other.along()))), corners.stream().reduce(middle, (one, other) -> new Spot(
                            Math.max(one.across(), other.across()), 0, Math.max(one.along(), other.along()))), middle
                                    .up());
        }

        boolean round(final double across, final double along) {
            return across >= least.across() && across <= most.across() && along >= least.along() && along <= most
                    .along();
        }
    }
}
