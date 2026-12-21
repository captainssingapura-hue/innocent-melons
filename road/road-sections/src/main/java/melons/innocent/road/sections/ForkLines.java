package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * The lines that go along a fork, the way its traffic goes: those its surface is straight between, and those its lanes
 * are told by.
 *
 * @param spec   the fork
 * @param parted that worked out from where its roads are one, whichever way the traffic goes
 */
record ForkLines(ForkSection spec, Parted parted) {

    /** The lanes of the two roads are beside each other until their lines are so far apart, in centimetres. */
    private static final double TOGETHER = 40;
    /** How far apart it is looked at where that is; and a line shorter than this is none. */
    private static final double LOOKED = 50;
    private static final double HAIR = 1;

    private boolean backward() {
        return spec.kind() == ForkSection.Kind.JOINING;
    }

    private Branch branch() {
        return parted.branch();
    }

    /**
     * Its left edge, either road's edge beside the other, and its right edge. Where the two are one, those between are
     * the line the branch hangs from, a hair to either side of it. At the nose they are where each road ends by itself,
     * so that what goes on from either meets this all the way across.
     */
    List<List<Pose>> surface(final double apart, final double from, final double to) {
        final List<List<Pose>> lines = List.of(along(apart, from, to, s -> parted.spine().at(s, 0)), along(apart, from,
                to, s -> parted.spine().at(s, branch().hinge(s) - half(s))), along(apart, from, to, s -> parted.spine()
                        .at(s, branch().hinge(s) + half(s))), along(apart, from, to, s -> parted.across(s, branch()
                                .wide(s))));
        return spec.side() == Side.RIGHT ? lines : lines.reversed();
    }

    /** Half of how far the two roads' edges are apart, or the hair that is taken where they are not. */
    private double half(final double s) {
        return Math.max(branch().near(s) - branch().edge(s), HAIR) / 2;
    }

    /**
     * Where its lanes' edges are from so far along it to so far: of either road, and between the two, as long as they
     * are together, only what is between lanes.
     */
    List<Ruled> ruled(final double apart, final double from, final double to) {
        final boolean right = spec.side() == Side.RIGHT;
        final int mains = branch().main().count();
        final int branches = branch().branch().count();
        final List<Ruled> ruled = new ArrayList<>();
        for (int k = 0; k < mains; k++) {
            final int line = k;
            ruled.add(new Ruled(along(apart, from, to, s -> main(s, line)), k > 0 ? Ruled.Kind.BETWEEN : outer(right)));
        }
        for (int k = 1; k <= branches; k++) {
            final int line = k;
            ruled.add(new Ruled(along(apart, from, to, s -> off(s, line)), k < branches ? Ruled.Kind.BETWEEN : outer(
                    !right)));
        }
        final double parts = parts();
        final double length = parted.spine().length();
        final double begins = backward() ? 0 : parts;
        final double ends = backward() ? length - parts : length;
        within(apart, Math.max(from, begins), Math.min(to, ends), s -> main(s, mains), outer(!right)).ifPresent(
                ruled::add);
        within(apart, Math.max(from, begins), Math.min(to, ends), s -> off(s, 0), outer(right)).ifPresent(ruled::add);
        if (spec.shared() == 0) {
            within(apart, Math.max(from, backward() ? ends : 0), Math.min(to, backward() ? length : begins), s ->
                    main(s, mains), Ruled.Kind.BETWEEN).ifPresent(ruled::add);
        }
        return List.copyOf(ruled);
    }

    private Ruled.Kind outer(final boolean left) {
        return left ? Ruled.Kind.LEFT : Ruled.Kind.RIGHT;
    }

    private Spine.Spot main(final double s, final int line) {
        return parted.spine().at(s, branch().mainLine(s, line));
    }

    private Spine.Spot off(final double s, final int line) {
        return parted.across(s, branch().line(s, line));
    }

    /** How far from where its roads are one their lanes are no longer beside each other. */
    private double parts() {
        final double length = parted.spine().length();
        final int mains = branch().main().count();
        double s = length;
        while (s > 0 && branch().near(s) + branch().line(s, 0) - branch().mainLine(s, mains) > TOGETHER) {
            s -= LOOKED;
        }
        return Math.max(0, s);
    }

    private Optional<Ruled> within(final double apart, final double from, final double to,
                                   final DoubleFunction<Spine.Spot> at, final Ruled.Kind kind) {
        return to - from < LOOKED ? Optional.empty() : Optional.of(new Ruled(along(apart, from, to, at), kind));
    }

    /** A line told the way the traffic goes, {@code at} being told from where the roads are one. */
    private List<Pose> along(final double apart, final double from, final double to,
                             final DoubleFunction<Spine.Spot> at) {
        final int steps = (int) Math.max(1, Math.ceil((to - from) / apart));
        final List<Pose> along = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double gone = from + (to - from) * k / steps;
            final Spine.Spot spot = at.apply(backward() ? parted.spine().length() - gone : gone);
            along.add(new Pose(spot.x(), spot.z(), parted.high(spot), 0));
        }
        return new Headed(along).poses();
    }
}
