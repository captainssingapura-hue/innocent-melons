package melons.innocent.testkit.trial;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * What the lanes are built of: blocks as wide as is said, {@code left} to {@code right}, of any outline that bulges
 * everywhere seen from the side.
 *
 * @param left  its left side
 * @param right its right side
 */
record Block(double left, double right) {

    /** One of that outline seen from the side: each corner how far along and how high, in order round it. */
    Umbrella.Fitted of(final double[]... outline) {
        final List<Spot> one = Arrays.stream(outline).map(at -> new Spot(left, at[1], at[0])).toList();
        final List<Spot> other = Arrays.stream(outline).map(at -> new Spot(right, at[1], at[0])).toList();
        final List<List<Spot>> faces = new ArrayList<>(List.of(one, other));
        for (int corner = 0; corner < one.size(); corner++) {
            final int next = (corner + 1) % one.size();
            faces.add(List.of(one.get(corner), one.get(next), other.get(next), other.get(corner)));
        }
        return solid(faces);
    }

    /** One that slopes across, level along its left side and {@code high} at its right, run on to and off by wedges. */
    Umbrella.Fitted across(final double from, final double wedge, final double along, final double high) {
        final Spot on = new Spot(left, 0, from + wedge);
        final Spot off = new Spot(left, 0, from + wedge + along);
        final Spot highOn = new Spot(right, high, from + wedge);
        final Spot highOff = new Spot(right, high, from + wedge + along);
        final Spot first = new Spot(right, 0, from);
        final Spot last = new Spot(right, 0, from + 2 * wedge + along);
        return solid(List.of(List.of(on, off, highOff, highOn), List.of(on, highOn, first),
                List.of(off, last, highOff), List.of(first, highOn, highOff, last), List.of(on, first, last, off)));
    }

    private Umbrella.Fitted solid(final List<List<Spot>> faces) {
        final Faceted solid = new Faceted(faces);
        return new Umbrella.Fitted(new Frame(), new Plain(solid.bounds(), solid));
    }
}
