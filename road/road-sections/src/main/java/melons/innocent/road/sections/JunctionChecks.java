package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.PriorityQueue;

/**
 * Whether a junction can be driven: each way through it wide enough round, clear of its edges, no steeper than its
 * roads may be and changing slope with no jolt; its edge going round it once; and no water standing.
 *
 * @param steepest how steep its roads may be, at most, in percent
 * @param turning  how fast it is turned in, and a road that leads gone across, in km/h
 * @param through  how fast it is gone straight through by who need not give way
 */
public record JunctionChecks(double steepest, double turning, double through) implements Scalar {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    private static final double KMH = 3.6;
    /** How far round a car turns, at the least, in centimetres. */
    private static final double TIGHTEST = 600;
    /** How far apart a way's slope is looked at, and over how long; how far apart places are looked at for water. */
    private static final double APART = 50;
    private static final int ABOUT = 3;
    private static final double GRID = 50;
    /** Water no deeper than this is a wet road, in centimetres; and how much over anything is nothing. */
    private static final double WET = 1;
    private static final double HAIR = 1e-3;
    private static final double STRAIGHT = 30;
    /** How hard a change of slope may push up or down on a car that goes over it, in metres a second squared. */
    private static final double JOLT = 0.5;

    /** Everything found wrong with {@code junction}; nothing, if it is sound. */
    public List<Finding> of(final JunctionWorks junction) {
        final List<Finding> found = new ArrayList<>();
        if (junction.ground().crossed()) {
            found.add(new Finding("its edge goes over itself, times", 1, 0, ""));
        }
        for (final Way way : junction.ways()) {
            final String name = "the way from " + way.comes() + ", lane " + way.in() + ", to " + way.goes() + ", lane "
                    + way.out();
            final Sweep path = junction.path(way);
            under(name + " goes round", path.tightest() / METRE, TIGHTEST / METRE, found);
            under(name + " is clear of the edge by", junction.clear(path) / METRE, JunctionWorks.CLEAR / METRE, found);
            sloped(name, junction, way, found);
        }
        final double deep = deepest(junction);
        if (deep > WET) {
            found.add(new Finding("water stands on it", deep, WET, "cm"));
        }
        return List.copyOf(found);
    }

    private void sloped(final String name, final JunctionWorks junction, final Way way, final List<Finding> found) {
        final List<Pose> path = junction.path(way, APART);
        final double turned = Math.abs(Math.IEEEremainder(junction.out(way.goes()).at().heading() - junction.in(way
                .comes()).at().heading(), 360));
        // whoever goes across a road that leads gives way to it, and goes as slowly as one who turns
        final List<JunctionSection.Lead> leads = junction.spec().leads();
        final boolean first = leads.isEmpty() ? turned < STRAIGHT : leads.contains(new JunctionSection.Lead(way.comes(),
                way.goes()));
        final double speed = (first ? through : turning) / KMH;
        double steep = 0;
        double sharpest = Double.POSITIVE_INFINITY;
        for (int k = ABOUT; k < path.size() - ABOUT; k++) {
            final double before = slope(path, k - ABOUT, k);
            final double after = slope(path, k, k + ABOUT);
            steep = Math.max(steep, Math.abs(before + after) / 2);
            sharpest = Math.min(sharpest, far(path, k - ABOUT, k + ABOUT) / 2 / Math.max(Math.abs(after - before)
                    / PERCENT, 1e-12));
        }
        if (steep > steepest + HAIR) {
            found.add(new Finding(name + " is steep", steep, steepest, "%"));
        }
        under(name + " goes over a hump or a dip, round", sharpest / METRE, speed * speed / JOLT, found);
    }

    private double slope(final List<Pose> path, final int one, final int other) {
        return PERCENT * (path.get(other).up() - path.get(one).up()) / far(path, one, other);
    }

    private double far(final List<Pose> path, final int one, final int other) {
        double far = 0;
        for (int k = one + 1; k <= other; k++) {
            far += StrictMath.hypot(path.get(k).x() - path.get(k - 1).x(), path.get(k).z() - path.get(k - 1).z());
        }
        return far;
    }

    /** How deep water stands at the deepest, that cannot run off over the edge, in centimetres. */
    private double deepest(final JunctionWorks junction) {
        final List<Pose> round = junction.outline(GRID);
        final double x0 = round.stream().mapToDouble(Pose::x).min().orElseThrow();
        final double z0 = round.stream().mapToDouble(Pose::z).min().orElseThrow();
        final int wide = (int) ((round.stream().mapToDouble(Pose::x).max().orElseThrow() - x0) / GRID) + 2;
        final int deep = (int) ((round.stream().mapToDouble(Pose::z).max().orElseThrow() - z0) / GRID) + 2;
        final double[] ground = new double[wide * deep];
        for (int k = 0; k < ground.length; k++) {
            final OptionalDouble high = junction.height(x0 + k % wide * GRID, z0 + k / wide * GRID);
            ground[k] = high.orElse(Double.NEGATIVE_INFINITY);
        }
        final double[] water = new double[ground.length];
        Arrays.fill(water, Double.POSITIVE_INFINITY);
        final PriorityQueue<Integer> next = new PriorityQueue<>(Comparator.comparingDouble(k -> water[k]));
        for (int k = 0; k < ground.length; k++) {
            if (ground[k] == Double.NEGATIVE_INFINITY || k % wide == 0 || k % wide == wide - 1 || k < wide || k
                    >= ground.length - wide) {
                water[k] = ground[k];
                next.add(k);
            }
        }
        double deepest = 0;
        // from the edge inward, the lowest first: water stands as high as the lowest way out for it
        while (!next.isEmpty()) {
            final int at = next.poll();
            for (final int by : new int[] {-1, 1, -wide, wide}) {
                final int to = at + by;
                if (to >= 0 && to < water.length && water[to] == Double.POSITIVE_INFINITY) {
                    water[to] = Math.max(ground[to], water[at]);
                    deepest = Math.max(deepest, water[to] - ground[to]);
                    next.add(to);
                }
            }
        }
        return deepest;
    }

    private void under(final String what, final double is, final double needs, final List<Finding> found) {
        if (is < needs - HAIR) {
            found.add(new Finding(what, is, needs, "m"));
        }
    }
}
