package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * What a network asks of its roads' heights: where one passes over another, so much between them wherever the two
 * overlap; where two run together, the same height; nowhere under the ground, nor steeper than a road
 * of its class may be; and otherwise as low as may be, bending
 * no more than it must.
 *
 * @param layout the network laid out level
 * @param roads  its roads looked at, by name
 * @param middle where the middle of each place's carriageway is, and half as wide as that is, by the place's number
 * @param clear  how much higher a road passing over another is, in metres
 */
record Asked(Layout layout, Map<String, Sampled> roads, List<double[]> middle, double clear)
        implements Scalar {

    /** How dearly the same height, the room between and the ground are wished, beside a bend and a metre of height. */
    private static final double SAME = 1e3;
    private static final double ROOM = 1e3;
    private static final double GROUND = 1e2;
    private static final double STEEP = 1e2;
    /** How high is as bad as bending as sharply as may be, in metres. */
    private static final double HIGH = 10;
    private static final double METRE = 100;
    /** How near the place a crossing is said to be at it is looked for, in centimetres. */
    private static final double ABOUT = 15_000;
    /** How far apart the edges of two roads that run together are where they do no more. */
    private static final double NOSE = 150;
    private static final int EVERY = 5;

    Asked(final Layout layout, final Map<String, Sampled> roads, final double clear) {
        this(layout, roads, roads.values().stream().flatMap(road -> IntStream.range(0, road.count())
                .mapToObj(k -> road.middle(road.at(k)))).toList(), clear);
    }

    /** Each road bending little and lying low, and on the ground at an end of its own. */
    void alone(final Wishes wishes) {
        for (final Sampled road : roads.values()) {
            final double apart = road.apart() / METRE;
            if (road.line().road().road().start() instanceof End.Placed) {
                wishes.add(new Wishes.Wish(new int[] {road.first()}, new double[] {1}, 0, SAME, false));
            }
            if (road.line().road().road().finish() instanceof End.Free) {
                wishes.add(new Wishes.Wish(new int[] {road.first() + road.count() - 1}, new double[] {1}, 0, SAME,
                        false));
            }
            for (int k = 0; k < road.count(); k++) {
                final int at = road.first() + k;
                wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, 0, apart / (HIGH * HIGH), false));
                wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, 0, GROUND, true));
                if (k > 0) {
                    for (final int way : new int[] {-1, 1}) {
                        wishes.add(new Wishes.Wish(new int[] {at - 1, at}, new double[] {-way, way},
                                -road.steep() * apart, STEEP, true));
                    }
                }
                if (k > 0 && k < road.count() - 1) {
                    final double bend = road.crest() / (apart * apart);
                    wishes.add(new Wishes.Wish(new int[] {at - 1, at, at + 1}, new double[] {bend, -2 * bend, bend}, 0,
                            apart, false));
                }
            }
        }
    }

    /** Each road as high as one it leaves or joins, as far as they run together; and which pairs of places do. */
    Set<Long> together(final Wishes wishes) {
        final Set<Long> together = new HashSet<>();
        layout.network().forks().stream().map(fork -> layout.forked(fork).orElseThrow()).forEach(forked -> {
            final Sampled branch = roads.get(forked.branch().road().name());
            final Sampled through = roads.get(forked.fork().road());
            final List<Parting.Beside> beside = new Parting(forked, branch.line()).until(NOSE);
            for (int k = 0; k < beside.size() + EVERY - 1; k += EVERY) {
                final Parting.Beside at = beside.get(Math.min(k, beside.size() - 1));
                final double s = forked.leaving() ? at.out() : branch.length() - at.out();
                final Share one = new Share(branch, s);
                final Share other = new Share(through, at.along());
                wishes.add(new Wishes.Wish(new int[] {one.before(), one.before() + 1, other.before(),
                    other.before() + 1}, new double[] {1 - one.on(), one.on(), other.on() - 1, -other.on()}, 0, SAME,
                        false));
                for (int a = 0; a <= 1; a++) {
                    for (int b = 0; b <= 1; b++) {
                        together.add(pair(one.before() + a, other.before() + b));
                    }
                }
            }
        });
        return together;
    }

    /** Room between two roads wherever one passes over the other as {@code crossing} says: each such wish. */
    List<Wishes.Wish> over(final Separation crossing, final Set<Long> together) {
        final Sampled upper = roads.get(crossing.upper());
        final Sampled lower = roads.get(crossing.lower());
        final double near = crossing.near() instanceof Given.Stated<Double>(final Double at) ? at : upper.length() / 2;
        final double about = crossing.near().stated().isPresent() ? ABOUT : upper.length();
        final List<Wishes.Wish> over = new ArrayList<>();
        for (int i = 0; i < upper.count(); i++) {
            if (Math.abs(upper.at(i) - near) > about) {
                continue;
            }
            final double[] a = middle.get(upper.first() + i);
            for (int j = 0; j < lower.count(); j++) {
                final double[] b = middle.get(lower.first() + j);
                if (Math.hypot(a[0] - b[0], a[1] - b[1]) < a[2] + b[2]
                        && !together.contains(pair(upper.first() + i, lower.first() + j))) {
                    over.add(new Wishes.Wish(new int[] {upper.first() + i, lower.first() + j}, new double[] {1, -1},
                            clear, ROOM, true));
                }
            }
        }
        return over;
    }

    /** Which pairs of places {@code room} is between. */
    Set<Long> pairs(final List<Wishes.Wish> room) {
        final Set<Long> pairs = new HashSet<>();
        room.forEach(wish -> pairs.add(pair(wish.places()[0], wish.places()[1])));
        return pairs;
    }

    private long pair(final int one, final int other) {
        return (long) Math.min(one, other) << 32 | Math.max(one, other);
    }

    /** Where between two of a road's places somewhere along it is: the one before it, and how far on to the next. */
    private record Share(int before, double on) {

        Share(final Sampled road, final double s) {
            this(road.first() + Math.clamp((int) (s / road.apart()), 0, road.count() - 2), s / road.apart());
        }

        Share {
            on = on - Math.floor(on);
        }
    }
}
