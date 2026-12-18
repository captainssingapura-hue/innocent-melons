package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Forking;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * What roads ask of one another's heights: where one passes over another, so much between them wherever the two
 * overlap; and where two run together, the same height.
 *
 * @param layout the network laid out level
 * @param roads  its roads looked at, by name
 * @param middle where the middle of each place's carriageway is, and half as wide as that is, by the place's number
 * @param clear  how much higher a road passing over another is, in metres, unless its headroom is said
 */
record Asked(Layout layout, Map<String, Sampled> roads, List<double[]> middle, double clear)
        implements Scalar {

    /** How dearly the same height and the room between are wished, beside a bend. */
    private static final double SAME = 1e3;
    private static final double ROOM = 1e3;
    /** How near the place a crossing is said to be at it is looked for, in centimetres. */
    private static final double ABOUT = 15_000;
    /** How far apart the edges of two roads that run together are where they do no more. */
    private static final double NOSE = 150;
    private static final int EVERY = 5;
    private static final double METRE = 100;
    /** How deep a deck is, in metres. */
    private static final double DECK = 1.2;
    /** How many places along a road there are between two parts of it that are each under another, at least. */
    private static final int APART = 4;
    /** Two roads that turn from each other by no more than this run along each other. */
    private static final double ASIDE = StrictMath.sin(Math.toRadians(25));

    Asked(final Layout layout, final Map<String, Sampled> roads, final double clear) {
        this(layout, roads, roads.values().stream().flatMap(road -> IntStream.range(0, road.count())
                .mapToObj(k -> road.middle(road.at(k)))).toList(), clear);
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

    /** Where its roads fork. */
    Forking forking() {
        return new Forking(layout, NOSE);
    }

    /**
     * Room between two roads wherever one passes over the other as {@code crossing} says: each such wish. None, if the
     * upper ends there, and not over the other's tunnel: it comes onto the other.
     */
    List<Wishes.Wish> over(final Separation crossing, final Set<Long> together, final Forking forking) {
        final Sampled upper = roads.get(crossing.upper());
        final Sampled lower = roads.get(crossing.lower());
        final List<int[]> over = lying(crossing, together, forking);
        return over.stream().anyMatch(at -> onto(upper, lower, at)) ? List.of() : across(upper, lower, over,
                near(crossing)).stream().map(at -> new Wishes.Wish(new int[] {upper.first() + at[0], lower.first()
                + at[1]}, new double[] {1, -1}, room(crossing), ROOM, true)).toList();
    }

    /**
     * The pairs of places where two roads that {@code crossing} says pass over each other do not, but only share
     * ground, the one beside the other, on its way up to a bridge or down from one: there neither keeps to the
     * other's height.
     */
    Set<Long> brushing(final Separation crossing, final Set<Long> together, final Forking forking) {
        final Sampled upper = roads.get(crossing.upper());
        final Sampled lower = roads.get(crossing.lower());
        final List<int[]> over = lying(crossing, together, forking);
        return over.stream().anyMatch(at -> onto(upper, lower, at)) ? Set.of() : over.stream().map(at ->
                pair(upper.first() + at[0], lower.first() + at[1])).collect(Collectors.toSet());
    }

    /** How much higher the upper road is to be: by the lower one's headroom, where that is said, and a deck. */
    private double room(final Separation crossing) {
        return layout.network().road(crossing.lower()).orElseThrow().headroom().stated().map(headroom -> headroom
                / METRE + DECK).orElse(clear);
    }

    private double near(final Separation crossing) {
        return crossing.near().or(roads.get(crossing.upper()).length() / 2);
    }

    /** Each place of the upper road of {@code crossing}, near it, that lies over one of the lower's, and which. */
    private List<int[]> lying(final Separation crossing, final Set<Long> together, final Forking forking) {
        final Sampled upper = roads.get(crossing.upper());
        final Sampled lower = roads.get(crossing.lower());
        final double near = near(crossing);
        final double about = crossing.near().stated().isPresent() ? ABOUT : upper.length();
        final List<int[]> over = new ArrayList<>();
        for (int i = 0; i < upper.count(); i++) {
            if (Math.abs(upper.at(i) - near) > about) {
                continue;
            }
            final double[] a = middle.get(upper.first() + i);
            for (int j = 0; j < lower.count(); j++) {
                final double[] b = middle.get(lower.first() + j);
                if (Math.hypot(a[0] - b[0], a[1] - b[1]) < a[2] + b[2]
                        && !together.contains(pair(upper.first() + i, lower.first() + j))
                        && !forking.at(upper.name(), upper.at(i), lower.name(), lower.at(j))) {
                    over.add(new int[] {i, j});
                }
            }
        }
        return over;
    }

    /** Whether {@code upper} ends there, on {@code lower} and not over a tunnel of it. */
    private boolean onto(final Sampled upper, final Sampled lower, final int[] at) {
        return ends(upper, at[0]) && under(upper, at[0]) == under(lower, at[1]);
    }

    /**
     * Those of the places where {@code upper} is over {@code lower} that are where it goes across it, if it does: where
     * the lower only runs beside it, on its way to pass under it or having passed over the same, it is not over that,
     * nor where the one's middle is nowhere on the other, the two only brushing, or stays to one side of it all
     * along. Where they cross twice, the place meant is the one {@code near} which it is said to be.
     */
    private List<int[]> across(final Sampled upper, final Sampled lower, final List<int[]> over,
                               final double near) {
        final List<List<int[]>> parts = new ArrayList<>();
        int last = Integer.MIN_VALUE / 2;
        for (final int[] at : over.stream().sorted(Comparator.comparingInt(at -> at[1])).toList()) {
            if (at[1] - last > APART) {
                parts.add(new ArrayList<>());
            }
            parts.getLast().add(at);
            last = at[1];
        }
        parts.removeIf(part -> part.stream().noneMatch(at -> on(upper, at[0], lower, at[1]) || on(lower, at[1], upper,
                at[0])) || part.stream().allMatch(at -> turned(upper, at[0], lower, at[1]) < ASIDE)
                && (part.stream().allMatch(at -> aside(upper, at[0], lower, at[1]) > 0)
                || part.stream().allMatch(at -> aside(upper, at[0], lower, at[1]) < 0)));
        final List<List<int[]>> crossing = parts.stream().filter(part -> part.stream().anyMatch(at ->
                turned(upper, at[0], lower, at[1]) > ASIDE)).toList();
        return (crossing.isEmpty() ? parts : crossing).stream().min(Comparator.comparingDouble(part -> part.stream()
                .mapToDouble(at -> Math.abs(upper.at(at[0]) - near)).min().orElseThrow())).orElse(List.of());
    }

    /** Whether the middle of {@code other} at a place is on {@code road} at one, or is between two of its places. */
    private boolean on(final Sampled road, final int k, final Sampled other, final int j) {
        return Math.abs(aside(road, k, other, j)) < Math.max(middle.get(road.first() + k)[2], Sampled.APART / 2);
    }

    /** How far to the right of the middle of {@code road} at a place that of {@code other} is at one. */
    private double aside(final Sampled road, final int k, final Sampled other, final int j) {
        final double[] a = middle.get(road.first() + k);
        final double[] b = middle.get(other.first() + j);
        final double heading = Math.toRadians(road.line().at(road.at(k)).heading());
        return (b[0] - a[0]) * StrictMath.cos(heading) - (b[1] - a[1]) * StrictMath.sin(heading);
    }

    /** How much two roads turn from each other at a place of each, whichever way each goes: the sine of it. */
    private double turned(final Sampled road, final int k, final Sampled other, final int j) {
        return Math.abs(StrictMath.sin(Math.toRadians(road.line().at(road.at(k)).heading() - other.line()
                .at(other.at(j)).heading())));
    }

    /**
     * Whether place {@code k} of a road is an end of it, at no other road that it says, nor one that goes on from it.
     */
    private boolean ends(final Sampled road, final int k) {
        final Road of = road.line().road().road();
        if (layout.network().forks().stream().anyMatch(fork -> fork.road().equals(road.name())
                && Math.abs(fork.at() - road.at(k)) < Sampled.APART)) {
            return false;
        }
        return k == 0 && of.start() instanceof End.Placed || k == road.count() - 1 && of.finish() instanceof End.Free;
    }

    private boolean under(final Sampled road, final int k) {
        return road.line().road().road().carried().stream().anyMatch(stretch -> stretch.carrier()
                instanceof Carrier.Tunnel && road.at(k) >= stretch.from() && road.at(k) <= stretch.to());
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
