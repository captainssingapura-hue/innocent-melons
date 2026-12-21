package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

/**
 * The roads' surface, all of it as one: how high it is at a place, and of which section that is, as the sections state
 * themselves. Where roads pass over one another it is the one nearest to a height. In metres, in the land's frame.
 */
final class Surface {

    private static final double METRE = 100;
    /** How finely a section's edge is followed to tell where it lies, in centimetres, and how much that may be out. */
    private static final double APART = 1_000;
    private static final double OUT = 200;
    /** How far over or under a height a surface may be, and how wide a crack between two sections is none. */
    private static final double STEP = 0.6;
    private static final double CRACK = 0.04;

    /** On a section, so high. */
    record On(String section, double up) {
    }

    /** A section, and the box it lies in on the map. */
    private record Lying(String name, Works works, double west, double east, double south, double north) {

        boolean over(final double x, final double z) {
            return x >= west && x <= east && z >= south && z <= north;
        }
    }

    private final double datum;
    private final MapWorks map;
    private final List<Lying> all = new ArrayList<>();

    /** Of {@code map}, on a land whose height of nothing is so many centimetres as the roads are told. */
    Surface(final MapWorks map, final double datum) {
        this.map = map;
        this.datum = datum;
        map.works().forEach((name, works) -> all.add(lying(name, works)));
    }

    private Lying lying(final String name, final Works works) {
        final List<Pose> round = works.outline(APART);
        return new Lying(name, works, round.stream().mapToDouble(Pose::x).min().orElseThrow() - OUT, round.stream()
                .mapToDouble(Pose::x).max().orElseThrow() + OUT, round.stream().mapToDouble(Pose::z).min().orElseThrow()
                        - OUT, round.stream().mapToDouble(Pose::z).max().orElseThrow() + OUT);
    }

    /** What is at a place about {@code up} high: of the section {@code near}, if that is there. */
    Optional<On> at(final String near, final double x, final double z, final double up) {
        final Optional<On> there = exactly(near, x, z, up);
        return there.isPresent() ? there : Stream.of(exactly(near, x + CRACK, z, up), exactly(near, x - CRACK, z, up),
                exactly(near, x, z + CRACK, up), exactly(near, x, z - CRACK, up)).flatMap(Optional::stream).findFirst();
    }

    private Optional<On> exactly(final String near, final double x, final double z, final double up) {
        final Optional<On> same = on(near, map.works().get(near), x, z, up);
        if (same.isPresent()) {
            return same;
        }
        Optional<On> best = Optional.empty();
        for (final Lying one : all) {
            if (one.over(x * METRE, z * METRE)) {
                final Optional<On> found = on(one.name(), one.works(), x, z, up);
                if (found.isPresent() && (best.isEmpty() || Math.abs(found.get().up() - up) < Math.abs(best.get().up()
                        - up))) {
                    best = found;
                }
            }
        }
        return best;
    }

    private Optional<On> on(final String name, final Works works, final double x, final double z, final double up) {
        double best = Double.POSITIVE_INFINITY;
        for (final double high : works.heights(x * METRE, z * METRE)) {
            final double there = (high - datum) / METRE;
            best = Math.abs(there - up) < Math.abs(best - up) ? there : best;
        }
        return Math.abs(best - up) <= STEP ? Optional.of(new On(name, best)) : Optional.empty();
    }
}
