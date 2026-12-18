package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where two expressways cross, every way from either on to the other, where traffic keeps right, on four levels: the
 * one under on the ground, the other over it, and the turns to the left on flyovers over both, those that cross one
 * another a level apart. From each way of either a way off leaves on the right, two lanes wide: it turns to the right,
 * round the corner, on to the other expressway, joining it on the right two lanes wide. A little way along it the left
 * of its lanes leaves it, on the left, for a flyover turning to the left over the middle; and a little way short of
 * its end the flyover from the other side that turns on to the same way joins it, on the left. Which crosses which is
 * found by numbers; how high each flyover is, {@link Flyovers}.
 *
 * @param name  what it is called
 * @param under the expressway on the ground, by name: its ways are it with " 1" and " 2"
 * @param over  the one over it
 * @param near  about where they cross, across the map and along it, in metres
 * @param out   how far before where they cross a way off leaves, and how far after a way on joins, in centimetres; as
 *              much nearer as fits on the straight on either side of where they cross
 * @param clear how far a way off is to be from the expressway it leaves before its flyover leaves it, and a way on
 *              from the one it joins where one joins it, line from line, in centimetres
 * @param turn  how far round a flyover turns
 */
record Stack(String name, String under, String over, Sweep.Spot near, double out, double clear, double turn)
        implements Scalar {

    private static final double METRE = 100;
    /** How far apart along a road it is looked whether it is straight, how bent it is not to be, and how far short of
     * where it bends ways off and on are, in centimetres. */
    private static final double STEP = 1_000;
    private static final double BENT = 1e-7;
    private static final double SHORT = 4_000;
    /** How near two flyovers on one level may come, in centimetres. */
    private static final double APART = 1_500;
    private static final CommonRoad.Slip RAMP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60);

    /**
     * What is said of where two expressways cross: which of its roads pass over which, and which level each flyover is
     * on, 2 the lowest.
     *
     * @param over   which pass over which
     * @param levels which level each flyover is on, by name
     */
    record Stacked(List<Separation> over, Map<String, Integer> levels) implements Scalar {
    }

    /** A way from one expressway on to the other, and where it leaves the one and joins the other. */
    private record Turn(String from, String to, boolean rightward, double off, double on) {
    }

    /** What the way from {@code from} on to {@code to} is called. */
    String way(final String from, final String to) {
        return name + ", " + from + " to " + to;
    }

    /** Its ways off and on, four, two lanes all along: the two expressways as they are laid out on {@code flat}. */
    List<Slip> rights(final Layout flat) {
        return turns(flat).stream().filter(Turn::rightward).map(right -> new Slip(new Street(way(right.from(),
                right.to()), RAMP, 2, 0), right.from(), right.to(), spot(flat, right.from(), right.off()), spot(flat,
                        right.to(), right.on()), 0, Side.RIGHT, Side.RIGHT, 0, 0)).toList();
    }

    /**
     * Its ways off and on, {@code rights}, as they are laid out on {@code laid}, and its flyovers, four: each flyover
     * leaving the way off its expressway where that is {@link #clear} of the expressway, and joining the way on to the
     * other where that is still as far clear of it; each way one lane fewer between.
     */
    List<Slip> slips(final Layout laid, final List<Slip> rights) {
        final Map<String, double[]> where = new LinkedHashMap<>();
        for (final Slip right : rights) {
            final Alignment line = laid.lines().get(right.street().name());
            final double length = line.road().length();
            // how far along it its flyover leaves, and how far short of its end the other joins
            where.put(right.street().name(), new double[] {cleared(line, laid.lines().get(right.from()), 0, STEP),
                    cleared(line, laid.lines().get(right.to()), length, -STEP)});
        }
        final List<Slip> slips = new ArrayList<>(rights.stream().map(right -> new Slip(right.street(), right.from(),
                right.to(), right.off(), right.on(), right.radius(), right.turning(), right.side(), where.get(right
                        .street().name())[0], where.get(right.street().name())[1])).toList());
        final List<Turn> turns = turns(laid);
        for (final Turn left : turns.stream().filter(turn -> !turn.rightward()).toList()) {
            final String off = way(left.from(), turns.stream().filter(one -> one.rightward() && one.from().equals(
                    left.from())).findFirst().orElseThrow().to());
            final String on = way(turns.stream().filter(one -> one.rightward() && one.to().equals(left.to()))
                    .findFirst().orElseThrow().from(), left.to());
            slips.add(new Slip(new Street(way(left.from(), left.to()), RAMP, 1, 0), off, on, spot(laid, off,
                    where.get(off)[0]), spot(laid, on, laid.lines().get(on).road().length() - where.get(on)[1]), turn,
                    Side.LEFT, Side.LEFT, 0, 0));
        }
        return slips;
    }

    /**
     * How far along {@code way} it first is {@link #clear} of {@code road}, going from {@code s} by {@code step}:
     * from its start onward, or from its end back, the distance either way.
     */
    private double cleared(final Alignment way, final Alignment road, final double s, final double step) {
        final List<Pose> beside = new ArrayList<>();
        for (double t = 0; t < road.road().length(); t += Math.abs(step)) {
            beside.add(road.at(t));
        }
        double at = s;
        while (at >= 0 && at <= way.road().length()) {
            final Pose here = way.at(at);
            if (beside.stream().mapToDouble(one -> Math.hypot(one.x() - here.x(), one.z() - here.z())).min()
                    .orElseThrow() >= clear) {
                return Math.abs(at - s);
            }
            at += step;
        }
        throw new IllegalArgumentException(name + ": " + way.road().road().name() + " is never clear of "
                + road.road().road().name());
    }

    /** Every way from one expressway on to the other, as they are laid out on {@code flat}. */
    private List<Turn> turns(final Layout flat) {
        final List<Turn> turns = new ArrayList<>();
        for (final List<String> roads : List.of(List.of(under, over), List.of(over, under))) {
            for (final String from : ways(roads.getFirst())) {
                for (final String to : ways(roads.getLast())) {
                    turns.add(turn(flat, from, to));
                }
            }
        }
        return turns;
    }

    /** What is said of it on {@code laid}, its ways off and on there: each crossing, and each flyover's level. */
    Stacked stacked(final Layout laid, final List<Slip> slips) {
        final Map<String, Integer> levels = new LinkedHashMap<>();
        ways(under).forEach(way -> levels.put(way, 0));
        ways(over).forEach(way -> levels.put(way, 1));
        final Crossed crossed = new Crossed(laid);
        for (final Slip slip : slips) {
            // a way off and on on the ground, crossing nothing; a flyover as low as it crosses no other flyover
            int level = slip.turning() == Side.RIGHT ? -1 : 2;
            while (level > 1 && crosses(crossed, slip, level, levels, slips)) {
                level++;
            }
            levels.put(slip.street().name(), level);
        }
        final List<Separation> over = new ArrayList<>();
        final List<String> all = List.copyOf(levels.keySet());
        for (int k = 0; k < all.size(); k++) {
            for (int j = k + 1; j < all.size(); j++) {
                final int one = levels.get(all.get(k));
                final int other = levels.get(all.get(j));
                final List<double[]> at = (one > 1 || other > 1 || one < 0 || other < 0) && !forked(slips, all.get(k),
                        all.get(j)) ? crossed.crossings(all.get(k), all.get(j)) : List.of();
                if (!at.isEmpty() && one < 2 && other < 2) {
                    throw new IllegalArgumentException(name + ": " + all.get(k) + " crosses " + all.get(j));
                }
                final boolean first = one > other;
                over.addAll(new Overpass.Over(first ? all.get(k) : all.get(j), first ? all.get(j) : all.get(k))
                        .separations(at.stream().map(both -> first ? both[0] : both[1]).toList()));
            }
        }
        final Map<String, Integer> flyovers = new LinkedHashMap<>();
        levels.forEach((road, level) -> {
            if (level > 1) {
                flyovers.put(road, level);
            }
        });
        return new Stacked(over, flyovers);
    }

    /** Whether one of {@code one} and {@code other} leaves the other or joins it, among {@code slips}: no crossing. */
    private boolean forked(final List<Slip> slips, final String one, final String other) {
        return slips.stream().anyMatch(slip -> slip.street().name().equals(one) && (slip.from().equals(other)
                || slip.to().equals(other)) || slip.street().name().equals(other) && (slip.from().equals(one)
                        || slip.to().equals(one)));
    }

    /** Whether {@code ramp} crosses any flyover said to be at {@code level}, or comes nearer it than {@link #APART}. */
    private boolean crosses(final Crossed crossed, final Slip ramp, final int level, final Map<String, Integer> levels,
                            final List<Slip> slips) {
        return levels.entrySet().stream().anyMatch(one -> one.getValue() == level && !forked(slips, ramp.street()
                .name(), one.getKey()) && (!crossed.crossings(ramp.street().name(), one.getKey()).isEmpty()
                        || crossed.nearest(ramp.street().name(), one.getKey()) < APART));
    }

    /** The way from {@code from} on to {@code to}: to the right, or to the left; and where it leaves and joins. */
    private Turn turn(final Layout flat, final String from, final String to) {
        final double[] at = crossing(flat, from, to);
        final Alignment one = flat.lines().get(from);
        final Alignment other = flat.lines().get(to);
        final double turned = ((other.at(at[1]).heading() - one.at(at[0]).heading()) % 360 + 360) % 360;
        return new Turn(from, to, turned < 180, at[0] - out * room(one, at[0], -1), at[1] + out * room(other, at[1],
                1));
    }


    /**
     * How much of the way out a way off or on fits on the straight of {@code line} from where they cross, {@code s}
     * along it, going {@code way}: before it, below nothing, or after it; so that none leaves or joins on a curve.
     */
    private double room(final Alignment line, final double s, final int way) {
        if (Math.abs(line.road().bend().at(s).value()) >= BENT) {
            // where they cross on a curve, as far as is asked: there is no straight to keep to
            return 1;
        }
        double straight = 0;
        while (straight < out && Math.abs(line.road().bend().at(s + way * straight).value()) < BENT) {
            straight += STEP;
        }
        return Math.min(1, (straight - SHORT) / out);
    }

    /** Where {@code one} and {@code other} cross, nearest where it is said they do: how far along each. */
    private double[] crossing(final Layout flat, final String one, final String other) {
        return new Crossed(flat).crossings(one, other).stream().min((a, b) -> Double.compare(off(flat, one, a[0]),
                off(flat, one, b[0]))).orElseThrow(() -> new IllegalArgumentException(name + ": " + one
                        + " does not cross " + other));
    }

    private double off(final Layout flat, final String road, final double s) {
        final Pose at = flat.lines().get(road).at(s);
        return Math.hypot(at.x() / METRE - near.x(), at.z() / METRE - near.z());
    }

    private Sweep.Spot spot(final Layout flat, final String road, final double s) {
        final Alignment line = flat.lines().get(road);
        final double length = line.road().length();
        final Pose at = line.at(((s % length) + length) % length);
        return new Sweep.Spot(at.x() / METRE, at.z() / METRE);
    }

    private List<String> ways(final String road) {
        return List.of(road + " 1", road + " 2");
    }
}
