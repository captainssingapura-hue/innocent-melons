package melons.innocent.road.tiles;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forking;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * How far roads are moved aside from where they are laid out, so that two beside each other, which a map may have all
 * but on top of each other, have room between them for what keeps the one's traffic from the other's. Of two that go
 * opposite ways each gives way to its left, as traffic keeps left, half of what is wanted; of two that go the same way,
 * and are at no fork of theirs, the slower does, away from the other. Each goes over to there and back gently; and a
 * road that leaves or joins one that is moved begins or ends where that one has come to be. Worked out once.
 */
final class Apart {

    /** How far apart two right edges are, at least: a barrier along each, and walls back to back between. */
    private static final double ROOM = 4 * Barrier.WIDE;
    /** How far apart roads are looked at; how far along one goes over; how far on a road at a fork is still held. */
    private static final double EVERY = 1_000;
    private static final int OVER = 8;
    private static final double HELD = 20_000;
    /** No nearer than this to opposite ways, or further apart up and down, two are not beside each other. */
    static final double OPPOSITE = -0.8;
    private static final double LEVEL = 300;
    private static final double ABOVE = 570;
    /** How far over each other two may be, and how wide a square places are sorted into. */
    private static final double MOST = 1_500;
    private static final double SQUARE = 2_500;
    /** How far from where two cross they cannot be kept apart, along either. */
    private static final double ABOUT = 20_000;
    private static final NavigableSet<Double> NONE = Collections.emptyNavigableSet();
    /** How often they are moved: what one held at a fork cannot give, the other then does. */
    private static final int TIMES = 4;

    /**
     * A place along a road, so far along it: its right edge, how wide it is, and the way across to the right; and how
     * fast the road is.
     */
    private record Spot(String road, double s, double x, double z, double up, double wide, double acrossX,
                        double acrossZ, double speed) {

        private long square(final int i, final int j) {
            return (long) (Math.floor(x / SQUARE) + i) << 32 ^ (long) (Math.floor(z / SQUARE) + j) & 0xFFFFFFFFL;
        }
    }

    private final Layout layout;
    private final Mending mending;
    private final Forking forking;
    private final Siblings siblings;
    private final Map<String, Double> speeds;
    private final Map<String, double[]> aside = new HashMap<>();
    /** Where along it a road has been seen on one side of another, by the names of the two and whether on the left. */
    private final Map<String, NavigableSet<Double>> sides = new HashMap<>();

    Apart(final Layout layout, final Mending mending) {
        this.layout = layout;
        this.mending = mending;
        this.forking = new Forking(layout, ROOM);
        this.siblings = new Siblings(layout);
        this.speeds = layout.network().roads().stream().collect(Collectors.toMap(Road::name, road -> layout.standards()
                .rules(road.asked(), layout.network().over(road)).orElseThrow().motion().speed()));
        layout.lines().forEach((road, line) -> aside.put(road, new double[(int) Math.ceil(line.road().length() / EVERY)
                + 1]));
        // looked at once for which cross, and then moved
        moved(0);
        for (int time = 0; time < TIMES; time++) {
            moved(1);
        }
    }

    /** How far to its left {@code road} is moved {@code s} along it. */
    double aside(final String road, final double s) {
        final double[] all = aside.get(road);
        final double at = Math.clamp(s / EVERY, 0, all.length - 1);
        final int k = Math.min((int) at, all.length - 2);
        return all[k] + (all[k + 1] - all[k]) * (at - k);
    }

    /** All moved by what is wanted, or by {@code share} of it. */
    private void moved(final double share) {
        final Map<Long, List<Spot>> squares = new HashMap<>();
        final Map<String, List<Spot>> spots = new HashMap<>();
        layout.lines().forEach((road, line) -> {
            final List<Spot> along = new ArrayList<>();
            for (int k = 0; k < aside.get(road).length; k++) {
                along.add(spot(road, line, Math.min(k * EVERY, line.road().length())));
                squares.computeIfAbsent(along.getLast().square(0, 0), square -> new ArrayList<>()).add(along.getLast());
            }
            spots.put(road, along);
        });
        final Map<String, double[]> more = new HashMap<>();
        spots.forEach((road, along) -> {
            final double[] wanted = along.stream().mapToDouble(spot -> wanted(spot, squares)).toArray();
            final double[] left = eased(Arrays.stream(wanted).map(by -> Math.max(0, by)).toArray());
            final double[] right = eased(Arrays.stream(wanted).map(by -> Math.max(0, -by)).toArray());
            more.put(road, IntStream.range(0, wanted.length).mapToDouble(k -> left[k] - right[k]).toArray());
        });
        more.forEach((road, by) -> {
            final double[] all = aside.get(road);
            for (int k = 0; k < all.length; k++) {
                all[k] += share * by[k] * free(road, k * EVERY);
            }
        });
        layout.network().forks().forEach(this::met);
    }

    private Spot spot(final String road, final Alignment line, final double s) {
        final Pose at = line.at(s);
        final double heading = Math.toRadians(at.heading());
        final double x = StrictMath.cos(heading);
        final double z = -StrictMath.sin(heading);
        final double out = line.road().edge(Side.RIGHT, s) - aside(road, s);
        return new Spot(road, s, at.x() + mending.x(road, s) + out * x, at.z() + mending.z(road, s) + out * z, at.up(),
                line.road().edge(Side.RIGHT, s) + line.road().edge(Side.LEFT, s), x, z, speeds.get(road));
    }

    /** How far a road is still to be moved at a place, to its left, or below nothing to its right. */
    private double wanted(final Spot spot, final Map<Long, List<Spot>> squares) {
        double wanted = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (final Spot other : squares.getOrDefault(spot.square(i, j), List.of())) {
                    final double ahead = (other.z() - spot.z()) * spot.acrossX() - (other.x() - spot.x())
                            * spot.acrossZ();
                    if (!other.road().equals(spot.road()) && Math.abs(ahead) <= EVERY / 2) {
                        final double by = wanted(spot, other);
                        wanted = Math.abs(by) > Math.abs(wanted) ? by : wanted;
                    }
                }
            }
        }
        return wanted;
    }

    /** The same, for one other road that is abreast of it there. */
    private double wanted(final Spot spot, final Spot other) {
        final double gap = (other.x() - spot.x()) * spot.acrossX() + (other.z() - spot.z()) * spot.acrossZ();
        final double alike = spot.acrossX() * other.acrossX() + spot.acrossZ() * other.acrossZ();
        final double higher = Math.abs(other.up() - spot.up());
        if (alike < OPPOSITE) {
            return gap > -MOST && gap < ROOM && higher < LEVEL ? (ROOM - gap) / 2 : 0;
        }
        if (alike < -OPPOSITE || higher > ABOVE || spot.speed() > other.speed() || crossing(spot, other)
                || forking.at(spot.road(), spot.s(), other.road(), other.s())
                || siblings.at(spot.road(), spot.s(), other.road(), other.s())) {
            return 0;
        }
        final boolean left = gap - other.wide() / 2 > -spot.wide() / 2;
        sides.computeIfAbsent(spot.road() + "/" + other.road() + "/" + left, pair -> new TreeSet<>()).add(spot.s());
        if (!sides.getOrDefault(spot.road() + "/" + other.road() + "/" + !left, NONE).subSet(spot.s() - ABOUT, spot.s()
                + ABOUT).isEmpty()) {
            // now on its left and now on its right: they cross, on the level
            return 0;
        }
        if (left) {
            return Math.max(0, ROOM - gap + other.wide());
        }
        // on its right, and slower
        return spot.speed() < other.speed() ? -Math.max(0, ROOM + spot.wide() + gap) : 0;
    }

    /** Whether either of two roads passes over the other thereabouts: there is no keeping them apart. */
    private boolean crossing(final Spot one, final Spot other) {
        return layout.network().separations().stream().anyMatch(over -> over(over, one, other)
                || over(over, other, one));
    }

    private boolean over(final Separation crossing, final Spot upper, final Spot lower) {
        return crossing.upper().equals(upper.road()) && crossing.lower().equals(lower.road())
                && (crossing.near().stated().isEmpty() || Math.abs(crossing.near().or(0.0) - upper.s()) < ABOUT);
    }

    /** No less than {@code wanted} anywhere, and going over gently. */
    private double[] eased(final double[] wanted) {
        final double[] most = new double[wanted.length];
        final double[] eased = new double[wanted.length];
        for (int k = 0; k < wanted.length; k++) {
            for (int i = Math.max(0, k - OVER); i <= Math.min(wanted.length - 1, k + OVER); i++) {
                most[k] = Math.max(most[k], wanted[i]);
            }
        }
        for (int k = 0; k < wanted.length; k++) {
            double sum = 0;
            for (int i = k - OVER; i <= k + OVER; i++) {
                sum += most[Math.clamp(i, 0, wanted.length - 1)];
            }
            eased[k] = sum / (2 * OVER + 1);
        }
        return eased;
    }

    /** How freely {@code road} may move {@code s} along it: not at all where it leaves or joins another. */
    private double free(final String road, final double s) {
        final Worked ends = layout.lines().get(road).road();
        double free = 1;
        for (final Fork fork : layout.network().forks()) {
            if (ends.road().start().equals(fork.gate())) {
                free = Math.min(free, s / HELD);
            }
            if (ends.road().finish().equals(fork.gate())) {
                free = Math.min(free, (ends.length() - s) / HELD);
            }
        }
        return Math.clamp(free, 0, 1);
    }

    /** The road that leaves or joins at {@code fork} moved with the one it does that to. */
    private void met(final Fork fork) {
        layout.forked(fork).ifPresent(forked -> {
            final String branch = forked.branch().road().name();
            final double[] all = aside.get(branch);
            final double off = aside(fork.road(), fork.at()) - aside(branch, forked.leaving() ? 0
                    : forked.branch().length());
            for (int k = 0; k < all.length; k++) {
                final double far = forked.leaving() ? k * EVERY : forked.branch().length() - k * EVERY;
                all[k] += off * Math.clamp(1 - far / HELD, 0, 1);
            }
        });
    }
}
