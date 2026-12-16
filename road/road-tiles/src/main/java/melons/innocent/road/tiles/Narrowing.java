package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where a road ends and others go on from it, or begins where others come into it, and it has lanes there that none of
 * them has: those lanes close before it ends, or open after it begins, as lanes do, so that no one drives off the end
 * of one. And so do those of a road that goes on from another near where that ends, or comes into one near where that
 * begins, which that has not. Each edge goes over by so much for each lane.
 *
 * @param ends the ends that do, by the road
 */
record Narrowing(Map<String, List<Close>> ends) implements Scalar {

    /** How long a lane takes to close, and how wide one is; in centimetres. */
    private static final double LONG = 8_000;
    private static final double LANE = 350;
    /** How near its end another leaves a road to go on from it there. */
    private static final double NEAR = 20_000;
    /** How much of a road is left at least, where its lanes close. */
    private static final double OPEN = 250;
    /** How little too wide does not matter. */
    private static final double LEAST = 50;

    /**
     * An end of a road that closes.
     *
     * @param at    how far along it that is
     * @param left  how much narrower it comes to be on its left
     * @param right and on its right
     * @param most  over how long a part of it, at most
     */
    record Close(double at, double left, double right, double most) implements Scalar {

        double left(final double s) {
            return share(left, s);
        }

        double right(final double s) {
            return share(right, s);
        }

        private double share(final double wide, final double s) {
            return wide * Math.max(0, 1 - Math.abs(s - at) / Math.min(most, LONG * Math.max(1, wide / LANE)));
        }
    }

    Narrowing(final Layout layout) {
        this(new HashMap<>());
        layout.lines().forEach((name, line) -> {
            final List<Close> closes = new ArrayList<>();
            if (line.road().road().finish() instanceof End.Free) {
                closes.addAll(closes(layout, line, true));
            }
            if (line.road().road().start() instanceof End.Placed) {
                closes.addAll(closes(layout, line, false));
            }
            if (!closes.isEmpty()) {
                ends.computeIfAbsent(name, road -> new ArrayList<>()).addAll(closes);
            }
        });
        layout.network().forks().forEach(fork -> branch(layout, layout.forked(fork).orElseThrow()));
    }

    /** The end of the road that leaves or joins at {@code forked}, if it closes to what the other one is there. */
    private void branch(final Layout layout, final Forked forked) {
        final double length = forked.through().road().length();
        final double at = forked.fork().at();
        if (at < NEAR || at > length - NEAR) {
            final String name = forked.branch().road().name();
            final Alignment branch = layout.lines().get(name);
            final double on = forked.leaving() ? 0 : forked.branch().length();
            final Pose gate = forked.gate();
            final Pose through = forked.through().at(at);
            final double before = Math.clamp(at + (forked.leaving() ? -Roads.STEP : Roads.STEP), 0, length);
            closed(branch, on, across(gate, through, -Math.max(forked.through().road().edge(Side.LEFT, at),
                    forked.through().road().edge(Side.LEFT, before))), across(gate, through, Math.max(forked.through()
                            .road().edge(Side.RIGHT, at), forked.through().road().edge(Side.RIGHT, before))))
                    .ifPresent(close -> ends.computeIfAbsent(name, road -> new ArrayList<>()).add(close));
        }
    }

    /** How much narrower {@code road} is made on its left {@code s} along it. */
    double left(final String road, final double s) {
        return ends.getOrDefault(road, List.of()).stream().mapToDouble(close -> close.left(s)).max().orElse(0);
    }

    /** And on its right. */
    double right(final String road, final double s) {
        return ends.getOrDefault(road, List.of()).stream().mapToDouble(close -> close.right(s)).max().orElse(0);
    }

    /** The end of {@code line}, or its start, if it closes: it has another road go on there, and lanes it has not. */
    private List<Close> closes(final Layout layout, final Alignment line, final boolean end) {
        final double length = line.road().length();
        final double at = end ? length : 0;
        double left = Double.POSITIVE_INFINITY;
        double right = Double.NEGATIVE_INFINITY;
        for (final Fork fork : layout.network().forks()) {
            final Forked forked = fork.road().equals(line.road().road().name()) && Math.abs(fork.at() - at) < NEAR
                    ? layout.forked(fork).orElseThrow() : null;
            if (forked != null && forked.leaving() == end && Math.abs(fork.at() - at) < forked.branch().length()) {
                final Alignment branch = layout.lines().get(forked.branch().road().name());
                final double on = end ? at - fork.at() : branch.road().length() - fork.at();
                left = Math.min(left, across(line.at(at), branch.at(on), -branch.road().edge(Side.LEFT, on)));
                right = Math.max(right, across(line.at(at), branch.at(on), branch.road().edge(Side.RIGHT, on)));
            }
        }
        return left > right ? List.of() : closed(line, at, left, right).stream().toList();
    }

    /**
     * What of {@code line} closes {@code at} an end of it, where only what is from {@code left} to {@code right} goes
     * on.
     */
    private Optional<Close> closed(final Alignment line, final double at, final double left, final double right) {
        final double outLeft = left + line.road().edge(Side.LEFT, at);
        final double outRight = line.road().edge(Side.RIGHT, at) - right;
        return outLeft < LEAST && outRight < LEAST || right - left < OPEN || right - OPEN < -line.road().edge(Side.LEFT,
                at) || left + OPEN > line.road().edge(Side.RIGHT, at) ? Optional.empty() : Optional.of(new Close(at,
                Math.max(0, outLeft), Math.max(0, outRight), line.road().length() / 2));
    }

    /** How far across from {@code from} a place {@code u} across from {@code other} is. */
    private double across(final Pose from, final Pose other, final double u) {
        final double way = Math.toRadians(other.heading());
        final double heading = Math.toRadians(from.heading());
        return (other.x() + u * StrictMath.cos(way) - from.x()) * StrictMath.cos(heading)
                - (other.z() - u * StrictMath.sin(way) - from.z()) * StrictMath.sin(heading);
    }
}
