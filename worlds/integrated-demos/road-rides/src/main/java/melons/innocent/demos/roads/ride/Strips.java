package melons.innocent.demos.roads.ride;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.Route;

/**
 * The strips there are for aeroplanes in a place.
 *
 * @param all them
 */
record Strips(List<Airstrip> all) {

    /** How far in from its end an aeroplane is stood, in metres. */
    private static final double IN = 15;

    Strips {
        all = List.copyOf(all);
    }

    /** None. */
    Strips() {
        this(List.of());
    }

    private Stream<Airstrip.Way> ways() {
        return all.stream().flatMap(strip -> Stream.of(strip.way(true), strip.way(false)));
    }

    /** Each way one of them is landed. */
    List<Airstrip.Way> landed() {
        return ways().filter(way -> way.use().landed()).toList();
    }

    /** The end nearest {@code at} that is taken off from. */
    Optional<Airstrip.Way> nearest(final Spot at) {
        return ways().filter(way -> way.use().left()).min(Comparator.comparingDouble(way -> way.at(IN).minus(at)
                .length()));
    }

    /** Where an aeroplane stands at that end. */
    Spot stands(final Airstrip.Way way) {
        return way.at(IN);
    }

    /**
     * From the end nearest {@code at} to the one numbered {@code to} of those landed on, or where that is none, round
     * and back to the same strip; so high, and so fast.
     */
    Optional<Route> route(final Spot at, final int to, final double high, final double speed) {
        return nearest(at).map(from -> new Route(from, to >= 0 && to < landed().size() ? landed().get(to) : landed()
                .stream().filter(way -> way.of().equals(from.of())).min(Comparator.comparingInt(way -> way.onwards()
                        == from.onwards() ? 0 : 1)).orElse(landed().getFirst()), high, speed));
    }
}
