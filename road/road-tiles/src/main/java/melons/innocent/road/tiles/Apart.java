package melons.innocent.road.tiles;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * How far roads are moved aside from where they are laid out, so that two going opposite ways beside each other, which
 * a map may have all but on top of each other, have room between them for what keeps the one's traffic from the
 * other's. Each gives way to its left, as traffic keeps left, half of what is wanted, and goes over to there and back
 * gently; and a road that leaves or joins one that is moved begins or ends where that one has come to be. Worked out
 * once.
 */
final class Apart {

    /** How far apart two right edges are, at least: a barrier along each, and walls back to back between. */
    private static final double ROOM = 4 * Barrier.WIDE;
    /** How far apart roads are looked at; how far along one goes over; how far on a road at a fork is still held. */
    private static final double EVERY = 1_000;
    private static final int OVER = 8;
    private static final double HELD = 20_000;
    /** No nearer than this to opposite ways, or further apart up and down, two are not beside each other. */
    private static final double OPPOSITE = -0.8;
    private static final double LEVEL = 300;
    /** How far over each other two may be, and how wide a square places are sorted into. */
    private static final double MOST = 1_500;
    private static final double SQUARE = 2_500;
    /** How often they are moved: what one held at a fork cannot give, the other then does. */
    private static final int TIMES = 4;

    /** A place along a road: its right edge, and the way across to the right. */
    private record Spot(String road, double x, double z, double up, double acrossX, double acrossZ) {

        private long square(final int i, final int j) {
            return (long) (Math.floor(x / SQUARE) + i) << 32 ^ (long) (Math.floor(z / SQUARE) + j) & 0xFFFFFFFFL;
        }
    }

    private final Layout layout;
    private final Map<String, double[]> aside = new HashMap<>();

    Apart(final Layout layout) {
        this.layout = layout;
        layout.lines().forEach((road, line) -> aside.put(road, new double[(int) Math.ceil(line.road().length() / EVERY)
                + 1]));
        for (int time = 0; time < TIMES; time++) {
            moved();
        }
    }

    /** How far to its left {@code road} is moved {@code s} along it. */
    double aside(final String road, final double s) {
        final double[] all = aside.get(road);
        final double at = Math.clamp(s / EVERY, 0, all.length - 1);
        final int k = Math.min((int) at, all.length - 2);
        return all[k] + (all[k + 1] - all[k]) * (at - k);
    }

    private void moved() {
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
        spots.forEach((road, along) -> more.put(road, eased(along.stream().mapToDouble(spot -> wanted(spot, squares))
                .toArray())));
        more.forEach((road, by) -> {
            final double[] all = aside.get(road);
            for (int k = 0; k < all.length; k++) {
                all[k] += by[k] * free(road, k * EVERY);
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
        return new Spot(road, at.x() + out * x, at.z() + out * z, at.up(), x, z);
    }

    /** How far a road is still to be moved at a place: half of what it is short of room there. */
    private double wanted(final Spot spot, final Map<Long, List<Spot>> squares) {
        double wanted = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (final Spot other : squares.getOrDefault(spot.square(i, j), List.of())) {
                    final double dx = other.x() - spot.x();
                    final double dz = other.z() - spot.z();
                    final double ahead = dz * spot.acrossX() - dx * spot.acrossZ();
                    final double gap = dx * spot.acrossX() + dz * spot.acrossZ();
                    if (!other.road().equals(spot.road()) && Math.abs(ahead) <= EVERY / 2 && gap > -MOST
                            && Math.abs(other.up() - spot.up()) < LEVEL && spot.acrossX() * other.acrossX()
                                    + spot.acrossZ() * other.acrossZ() < OPPOSITE) {
                        wanted = Math.max(wanted, (ROOM - gap) / 2);
                    }
                }
            }
        }
        return wanted;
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
