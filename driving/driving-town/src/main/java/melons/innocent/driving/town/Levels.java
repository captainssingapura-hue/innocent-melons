package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * How high the roads of a made-up map lie where one passes over another, said in its spec: the road over level across
 * the one under, {@link #CLEAR} over it; and the one under lowered so far, where that is asked, and back on the ground
 * a way off. Everywhere else its roads are as their sections and the pieces at their ends say.
 *
 * @param standards what they are built to
 * @param dips      how far below the ground each road under lies where another passes over it, by the two roads'
 *                  names, the one under first; where it is not asked, on the ground
 */
record Levels(Standards standards, Map<List<String>, Double> dips) implements Scalar {

    /** How far a road over another is over it: the room kept clear over that, its deck, and a little besides. */
    static final double CLEAR = 700;
    /**
     * How far either side of where it crosses a road over another is level, and how far past the outermost of those
     * that pass over it close together a road lowered under them is.
     */
    private static final double OVER = 1_600;
    private static final double UNDER = 5_000;
    /** How far apart along it two roads passing over one lowered under them are, at most, to be gone under at once. */
    private static final double TOGETHER = 40_000;
    /** How steeply a road lowered under others goes down to them and comes back up, about; and how far, at least. */
    private static final double GENTLY = 0.03;
    private static final double SHORTEST = 10_000;

    Levels {
        dips = Map.copyOf(dips);
    }

    /** {@code network}, how high its roads are where one passes over another said. */
    Network levelled(final Network network) {
        final Layout layout = new Layout(network, standards);
        final Map<String, TreeMap<Double, Double>> said = new LinkedHashMap<>();
        final Map<String, TreeMap<Double, Double>> under = new LinkedHashMap<>();
        for (final Separation over : network.separations()) {
            final double[] at = new Crossings(layout).at(over);
            final double dip = dips.getOrDefault(List.of(over.lower(), over.upper()), 0.0);
            for (final double side : new double[] {-1, 1}) {
                said(said, over.upper(), at[0] + side * OVER, layout).put(at[0] + side * OVER, dip + CLEAR);
            }
            if (dip != 0) {
                under.computeIfAbsent(over.lower(), road -> new TreeMap<>()).merge(at[1], dip, Math::min);
            }
        }
        under.forEach((road, crossed) -> lowered(said, road, crossed, layout));
        final List<Road> roads = network.roads().stream().map(road -> said.containsKey(road.name()) ? at(road,
                said.get(road.name())) : road).toList();
        return new Network(network.governed(), roads, network.junctions(), network.forks(), network.separations(),
                network.landmarks());
    }

    /**
     * {@code road} lowered under those that pass over it, {@code crossed} saying where and how far down: under each
     * that are close together at once, level from before the first to past the last, as far down as the deepest asks,
     * and back on the ground as far off as lets it go down and up gently.
     */
    private void lowered(final Map<String, TreeMap<Double, Double>> said, final String road,
                         final TreeMap<Double, Double> crossed, final Layout layout) {
        double first = crossed.firstKey();
        double last = first;
        double deepest = 0;
        for (final Map.Entry<Double, Double> one : crossed.entrySet()) {
            if (one.getKey() - last > TOGETHER) {
                lowered(said, road, first, last, deepest, layout);
                first = one.getKey();
                deepest = 0;
            }
            last = one.getKey();
            deepest = Math.min(deepest, one.getValue());
        }
        lowered(said, road, first, last, deepest, layout);
    }

    private void lowered(final Map<String, TreeMap<Double, Double>> said, final String road, final double first,
                         final double last, final double deepest, final Layout layout) {
        final double gone = Math.max(SHORTEST, -deepest / GENTLY);
        said(said, road, first - UNDER - gone, layout).put(first - UNDER - gone, 0.0);
        said(said, road, first - UNDER, layout).put(first - UNDER, deepest);
        said(said, road, last + UNDER, layout).put(last + UNDER, deepest);
        said(said, road, last + UNDER + gone, layout).put(last + UNDER + gone, 0.0);
    }

    private TreeMap<Double, Double> said(final Map<String, TreeMap<Double, Double>> said, final String road,
                                         final double s, final Layout layout) {
        final double whole = layout.lines().get(road).road().length();
        if (s <= 0 || s >= whole) {
            throw new IllegalArgumentException(road + " has no room for how high it is said to be " + s / 100
                    + " m along it");
        }
        return said.computeIfAbsent(road, name -> new TreeMap<>());
    }

    /**
     * {@code road}, so high at each place so far along it as {@code heights} says: each the end of a section, cut there
     * if it is not one already. A section cut keeps how high it is said to begin in its first piece, and how high it is
     * said to end in its last.
     */
    private Road at(final Road road, final TreeMap<Double, Double> heights) {
        final List<Section> sections = new ArrayList<>();
        double begins = 0;
        for (final Section section : road.sections()) {
            final double ends = begins + section.length().or(0.0);
            double from = begins;
            for (final Map.Entry<Double, Double> height : heights.subMap(begins, false, ends, true).entrySet()) {
                final Section piece = from == begins && height.getKey() == ends ? section
                        : section.then(height.getKey() - from);
                final Section begun = from == begins ? section.start().stated().map(piece::from).orElse(piece) : piece;
                sections.add(begun.to(new Elevation(height.getValue())));
                from = height.getKey();
            }
            if (from == begins) {
                sections.add(section);
            } else if (from < ends) {
                final Section rest = section.then(ends - from);
                sections.add(section.end().stated().map(rest::to).orElse(rest));
            }
            begins = ends;
        }
        return road.laid(sections);
    }
}
