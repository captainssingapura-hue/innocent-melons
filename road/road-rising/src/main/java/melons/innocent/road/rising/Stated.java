package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.SectionValues;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * The elevations that are said, and what they are told from: what is never altered, the rest of the heights being
 * worked out round them.
 *
 * @param elevations them
 * @param datum      how high what they are told from is
 */
public record Stated(SectionValues<Elevation> elevations, Datum datum) implements Scalar {

    private static final double METRE = 100;
    /** How far off what is said a road may be, in metres, and how much steeper than it may be, and nothing be said. */
    private static final double OFF = 0.1;
    private static final double STEEPER = 0.005;

    /** None said. */
    public Stated() {
        this(new SectionValues<>(), new FlatLand());
    }

    /** How high each place of {@code roads} that has its elevation said is, in metres, by the place's number. */
    Map<Integer, Double> places(final Network network, final Collection<Sampled> roads) {
        final List<String> problems = elevations.problems(network);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException("elevations: " + String.join("; ", problems));
        }
        final Map<Integer, Double> places = new HashMap<>();
        for (final Sampled road : roads) {
            for (int k = 0; k < road.count(); k++) {
                final double s = road.at(k);
                final int place = road.first() + k;
                elevations.at(road.name(), s).ifPresent(said -> places.put(place, height(road, s, said) / METRE));
            }
            // a section shorter than places are apart has none in it: it is said of the nearest
            elevations.said().stream().filter(said -> said.section().road().equals(road.name())).forEach(said -> {
                final double s = (said.section().from() + said.section().to()) / 2;
                places.computeIfAbsent(road.first() + (int) Math.round(s / road.apart()), place -> height(road, s,
                        said.value()) / METRE);
            });
        }
        return places;
    }

    /**
     * What is wrong with {@code heights} for what is {@code said} of some of them: a road off it, or too steep by it.
     */
    List<String> unmet(final Collection<Sampled> roads, final Map<Integer, Double> said, final double[] heights) {
        final List<String> unmet = new ArrayList<>();
        for (final Sampled road : roads) {
            if (IntStream.range(road.first(), road.first() + road.count()).noneMatch(said::containsKey)) {
                continue;
            }
            double off = 0;
            double steep = 0;
            for (int k = 0; k < road.count(); k++) {
                final int at = road.first() + k;
                off = Math.max(off, Math.abs(heights[at] - said.getOrDefault(at, heights[at])));
                steep = k == 0 ? 0 : Math.max(steep, Math.abs(heights[at] - heights[at - 1]) / road.apart() * METRE);
            }
            if (off > OFF) {
                unmet.add(String.format(Locale.ROOT, "%s is %.1f m off what is said", road.name(), off));
            }
            if (steep > road.steep() + STEEPER) {
                unmet.add(String.format(Locale.ROOT, "%s is as steep as %.0f%%, where it may be %.0f%%, to lie as is"
                        + " said", road.name(), steep * 100, road.steep() * 100));
            }
        }
        return unmet;
    }

    private double height(final Sampled road, final double s, final Elevation said) {
        return switch (said) {
            case Elevation.Absolute(final double up) -> up;
            case Elevation.Relative(final Elevation.Level level, final double over) -> {
                final Pose at = road.line().at(s);
                yield over + datum.height(level, at.x(), at.z()).orElseThrow(() -> new IllegalArgumentException(
                        road.name() + " is said to lie so far from the " + level.name().toLowerCase(Locale.ROOT)
                                + " " + Math.round(s / METRE) + " m along it,"
                                + " and how high that is there is not known"));
            }
        };
    }
}
