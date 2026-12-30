package melons.innocent.maps.airfield;

import com.example.fxsuite.taxonomy.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;

/**
 * A flat piece of the ground laid with something, level across, and as steep all along: a runway, a taxiway or a strip.
 * In metres.
 *
 * @param called  what it is called
 * @param from    the middle of its near end, its height over the field
 * @param heading which way it goes from there, to the right of the way along, in radians
 * @param far     how long it is
 * @param wide    how wide
 * @param steep   how much it rises for each metre
 * @param of      what it is made of
 * @param marks   what is painted on it, in no other's way
 * @param yellow  whether that is yellow, and not white
 */
record Slab(String called, Spot from, double heading, double far, double wide, double steep, Node of, List<Mark> marks,
            boolean yellow) {

    /** How long each length of it is laid, at the most. */
    private static final double LENGTH = 300;
    /** How far in from its edges the land is dug from under it, and how far that slopes down. */
    private static final double IN = 3;

    Slab {
        marks = List.copyOf(marks);
    }

    /** How far to its right a spot is, and how far on from its near end. */
    double beside(final double across, final double along) {
        return (across - from.across()) * Math.cos(heading) - (along - from.along()) * Math.sin(heading);
    }

    double on(final double across, final double along) {
        return (across - from.across()) * Math.sin(heading) + (along - from.along()) * Math.cos(heading);
    }

    /** How far outside it a spot is; within it, less than nothing by how far its nearest edge is. */
    double outside(final double across, final double along) {
        final double aside = Math.abs(beside(across, along)) - wide / 2;
        final double on = Math.abs(on(across, along) - far / 2) - far / 2;
        return aside > 0 && on > 0 ? Math.hypot(aside, on) : Math.max(aside, on);
    }

    /** Whether the land under a spot is dug for it. */
    boolean dug(final double across, final double along) {
        return outside(across, along) < -IN;
    }

    /** How high its plane is over the field at a spot, on it or beside it; no further on than its ends. */
    double high(final double across, final double along) {
        return from.up() + steep * Math.clamp(on(across, along), 0, far);
    }

    /** The spot so far to the right of its middle and so far on, on its plane. */
    Spot at(final double right, final double on) {
        return from.plus(new Spot(right * Math.cos(heading) + on * Math.sin(heading), steep * on, on * Math.cos(heading)
                - right * Math.sin(heading)));
    }

    /** It in lengths, each laid by itself, on a field so high. */
    List<Laid> laid(final double field) {
        final int many = (int) Math.ceil(far / LENGTH - 1e-9);
        final List<Laid> all = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            all.add(new Laid(this, k, far * k / many, far * (k + 1) / many, field));
        }
        return all;
    }

    /** What of it is painted between two places along it, or what is not, as few rectangles as go across it. */
    List<Mark> pieces(final double near, final double end, final boolean painted) {
        final List<Double> on = cuts(near, end, marks.stream().flatMap(mark -> Stream.of(mark.near(), mark.far())));
        final List<Mark> pieces = new ArrayList<>();
        for (int k = 0; k + 1 < on.size(); k++) {
            final double low = on.get(k);
            final double high = on.get(k + 1);
            final double middle = (low + high) / 2;
            final List<Mark> here = marks.stream().filter(mark -> mark.near() < middle && mark.far() > middle).toList();
            final List<Double> aside = cuts(-wide / 2, wide / 2, here.stream().flatMap(mark -> Stream.of(mark.left(),
                    mark .right())));
            final Predicate<Double> is = across -> here.stream().anyMatch(mark -> mark.holds(across, middle)) ==
                    painted;
            for (int j = 0; j + 1 < aside.size(); j++) {
                if (is.test((aside.get(j) + aside.get(j + 1)) / 2)) {
                    pieces.add(new Mark(aside.get(j), aside.get(j + 1), low, high));
                }
            }
        }
        return pieces;
    }

    private List<Double> cuts(final double least, final double most, final Stream<Double> between) {
        return DoubleStream.concat(DoubleStream.of(least, most), between.mapToDouble(cut -> cut).filter(cut -> cut >
                least && cut < most)).sorted().distinct().boxed().toList();
    }
}
