package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A line on the ground, corner after corner.
 *
 * @param line its corners
 */
record Drawn(List<Spot> line) {

    /** Nearer together than cells are, so that the line has no hole; far north they are narrower than high. */
    private static final double STEP = 0.3;

    /** Its straight pieces, in turn. */
    List<Leg> legs() {
        return IntStream.range(1, line.size()).mapToObj(to -> new Leg(line.get(to - 1), line.get(to))).toList();
    }

    /** The cells of the ground it goes over, with none left out between two. */
    IntStream over(final Ground ground) {
        return legs().stream().flatMapToInt(leg -> {
            final double narrow = Math.min(ground.narrow(ground.cell(leg.at(0))), ground.narrow(ground.cell(leg
                    .at(1))));
            final int steps = (int) Math.ceil(leg.km() / Ground.KM / narrow / STEP) + 1;
            return IntStream.rangeClosed(0, steps).map(step -> ground.cell(leg.at((double) step / steps)));
        });
    }

    /** How far a spot is from it, in kilometres. */
    double off(final Spot spot) {
        return legs().stream().mapToDouble(leg -> leg.off(spot)).min().orElseThrow();
    }

    /** The spot of it nearest to another. */
    Spot nearest(final Spot spot) {
        final Leg leg = legs().stream().min(Comparator.comparingDouble(one -> one.off(spot))).orElseThrow();
        return leg.at(leg.along(spot));
    }
}
