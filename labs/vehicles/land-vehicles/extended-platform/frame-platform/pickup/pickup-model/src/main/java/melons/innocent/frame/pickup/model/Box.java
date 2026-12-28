package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Channel;
import melons.innocent.frame.model.Places;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.pickup.spec.Pressed;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.List;
import java.util.stream.Stream;

/**
 * A closed box of two channels pressed from sheet, the inner one's flanges inside the outer one's, a weld along each
 * lap: what a rail is, however it bends. In the rail's own frame, in centimetres.
 *
 * @param run     how its four sides run
 * @param pressed how it is pressed and closed
 * @param thick   how thick its steel is
 * @param seam    how wide the inner channel's flanges are, from its web's back, all along; the outer one's reach over
 *                them by the lap
 * @param outer   the holes in its outer side
 * @param inner   the holes in its inner side
 * @param apart   how far apart the places along it is drawn between are; as long as it is, where it is straight
 */
record Box(Run run, Pressed pressed, double thick, double seam, List<Punched> outer, List<Punched> inner,
           double apart) {

    private static final int ROUND = 24;

    /** A hole where it is in the rail's own frame: {@code along} and {@code up}, {@code length} by {@code high}. */
    record Punched(double along, double up, double length, double high) {
    }

    /** All of it, one form. */
    Mesh form() {
        return new Shapes(ROUND).joined(List.of(outside(), inside(), weld(1), weld(-1)));
    }

    /** Its outer channel, holes and all. */
    Mesh outside() {
        return new Channel(run, cuts(), true, this::over, thick, pressed.bend(), drawn(outer)).mesh();
    }

    /** Its inner channel, its flanges inside the outer one's. */
    Mesh inside() {
        return new Channel(run.within(thick), cuts(), false, along -> seam, thick, pressed.bend(), drawn(inner))
                .mesh();
    }

    /**
     * The weld along the lap at its top ({@code up} 1) or its bottom (-1): as high as the sheet is thick, and as wide,
     * unless the inner channel's flange is not flat so far.
     */
    Mesh weld(final int up) {
        final Run within = run.within(thick);
        final double flat = seam - pressed.lap() - pressed.bend() - thick;
        return new Bead(along -> new Vec3(run.at(along).outer() - over(along), level(within.at(along), up), along),
                -Math.min(thick, flat), along -> level(run.at(along), up) - level(within.at(along), up), cuts()).mesh();
    }

    private double level(final Section at, final int up) {
        return up > 0 ? at.top() : at.bottom();
    }

    /** How wide the outer channel's flanges are at {@code along}. */
    private double over(final double along) {
        return run.at(along).wide() + pressed.lap() - seam;
    }

    /** The places along it is drawn between, from the front back. */
    private List<Double> cuts() {
        return new Places(run.last(), run.first(), apart, Stream.concat(outer.stream(), inner.stream())
                .map(h -> new Places.Span(h.along(), h.length())).toList()).all().reversed();
    }

    private List<List<Spot>> drawn(final List<Punched> holes) {
        return holes.stream().map(h -> new Outlines(ROUND).slot(new Spot(h.along(), h.up()), h.length(), h.high()))
                .toList();
    }
}
