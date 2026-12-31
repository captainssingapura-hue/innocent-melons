package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Hung;
import melons.innocent.core.vehicles.Spoilers;
import melons.innocent.core.vehicles.Wing;

/**
 * A wing, a tail or a fin as the air has it: in lengths, thickest a third of the way back and sharp behind, and what is
 * hinged to it a piece of its own, which turns about its hinge as it is flown.
 *
 * @param wing   it
 * @param called what it is called
 * @param thick  how thick it is, of how deep
 */
record Surfaces(Wing wing, String called, double thick) {

    private static final double CM = 100;
    /** How thick it is so far back, of all it is. */
    private double[][] profile() {
        return new double[][] {{0, 0.12}, {0.05, 0.6}, {0.3, 1}, {0.6, 0.74}, {1, 0.05}};
    }

    /** How wide the gap before and beside what is hinged is, of how deep it is there and of how long it is. */
    private static final double GAP = 0.012;
    /** Half how thick what lies on it is, in metres. */
    private static final double PROUD = 0.02;

    void drawn(final Shapes to) {
        final List<Double> ends = new ArrayList<>(Stream.concat(Stream.of(0.0, 1.0), wing.hinges().stream().flatMap(
                hinge -> Stream.of(hinge.from(), hinge.to()))).distinct().sorted().toList());
        final List<Mesh> fixed = new ArrayList<>();
        for (final int side : wing.both() ? new int[] {1, -1} : new int[] {1}) {
            for (int piece = 0; piece + 1 < ends.size(); piece++) {
                final double from = ends.get(piece);
                final double till = ends.get(piece + 1);
                final Optional<Hinge> hinge = wing.hinges().stream().filter(one -> one.from() <= from && one
                        .to() >= till).findFirst();
                fixed.add(length(side, from, till, 0, hinge.map(one -> 1 - one.deep() - GAP).orElse(1.0), new Vec3(0, 0,
                        0)));
            }
        }
        to.put(Shape.Sort.BODY, called, fixed);
        wing.hung().forEach(hung -> hung(hung, to));
    }

    private void hung(final Hung hung, final Shapes to) {
        final Hinge hinge = hung.hinge();
        final Vec3 at = vec(hung.at());
        final String side = !wing.both() ? "" : hung.side() > 0 ? "right " : "left ";
        if (hinge.by() == Hinge.By.SPOILS) {
            to.spinning(Shape.Sort.WING, side + called + "'s spoilers", List.of(plate(hung.side(), wing.spoils()
                    .orElseThrow(), at)), at, Shape.Spins.SHAFT);
            return;
        }
        to.spinning(Shape.Sort.WING, side + called + "'s " + hinge.by().name().toLowerCase(Locale.ROOT), List.of(length(
                hung.side(), hinge.from() + GAP / 2, hinge.to() - GAP / 2, 1 - hinge.deep(), 1, at)), at,
                Shape.Spins.SHAFT);
    }

    /** What lies on its upper side, a little proud of it, seen from {@code by}. */
    private Mesh plate(final int side, final Spoilers one, final Vec3 by) {
        return new Slab(laid(side, one.from(), one, by), laid(side, one.to(), one, by)).mesh();
    }

    private List<Vec3> laid(final int side, final double share, final Spoilers one, final Vec3 by) {
        final List<Vec3> all = new ArrayList<>();
        final double last = one.starts() + one.deep();
        for (final double[] corner : new double[][] {{one.starts(), PROUD}, {last, PROUD}, {last, -PROUD},
                {one.starts(), -PROUD}}) {
            final double deep = wing.deep(share);
            all.add(vec(wing.sided(wing.at(share).plus(wing.ahead().times((0.25 - corner[0]) * deep)).plus(wing.faces()
                    .times(thick / 2 * full(corner[0]) * deep + corner[1])), side)).minus(by));
        }
        return all;
    }

    /** From one share of the way to its tip to another, and from one of the way back to another, seen from {@code by}.
     * */
    private Mesh length(final int side, final double from, final double till, final double first, final double last,
                        final Vec3 by) {
        return new Slab(outline(side, from, first, last, by), outline(side, till, first, last, by)).mesh();
    }

    private List<Vec3> outline(final int side, final double share, final double first, final double last,
                               final Vec3 by) {
        final List<Double> back = Stream.concat(Stream.of(first, last), Stream.of(profile()).map(one -> one[0]).filter(
                one -> one > first && one < last)).sorted().toList();
        final List<Vec3> over = new ArrayList<>();
        final List<Vec3> under = new ArrayList<>();
        for (final double far : back) {
            final Spot on = wing.at(share).plus(wing.ahead().times((0.25 - far) * wing.deep(share)));
            final Spot half = wing.faces().times(thick / 2 * full(far) * wing.deep(share));
            over.add(vec(wing.sided(on.plus(half), side)).minus(by));
            under.add(vec(wing.sided(on.minus(half), side)).minus(by));
        }
        Collections.reverse(under);
        over.addAll(under);
        return over;
    }

    private double full(final double far) {
        final double[][] profile = profile();
        int next = 1;
        while (profile[next][0] < far) {
            next++;
        }
        final double[] one = profile[next - 1];
        final double[] other = profile[next];
        return one[1] + (other[1] - one[1]) * (far - one[0]) / (other[0] - one[0]);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along()).times(CM);
    }
}
