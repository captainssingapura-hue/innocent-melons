package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.LandingLegs;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a container trailer's landing legs are bolted to: each side a bracket of sheet, open toward the beam, down from
 * between its flanges to well under it; and two strips slanting to that from under the beam, one ahead and one behind.
 *
 * @param frame the frame they are of
 */
record TrailerLegBrackets(ContainerTrailerFrame frame) {

    static final String BRACKET = "landing leg bracket";
    static final String AHEAD = "landing leg strut, front";
    static final String BEHIND = "landing leg strut, rear";
    /** How far round the hole is that the legs' shaft goes through, in the beam's web and in the bracket. */
    static final double HOLE = 2.4;
    private static final int ROUND = 24;
    /** How high the bracket's bottom is, and how far out its inner edge is under and beside the beam. */
    private static final double LOW = 56;
    private static final double INNER = 52.05;
    /** A strut: how wide, how far out its middle is at its top and at its bottom, how far off the bracket its top. */
    private static final double WIDE = 5.9;
    private static final double TOP_OUT = 47.95;
    private static final double BOTTOM_OUT = 55.45;
    private static final double SPREAD = 18.3;
    private static final double FOOT = 56.6;

    List<TrailerPiece> pieces() {
        return List.of(bracket(), strut(AHEAD, 1), strut(BEHIND, -1));
    }

    List<TrailerWeld> welds() {
        final LandingLegs legs = frame.legs();
        final double under = under();
        final List<TrailerWeld> all = new ArrayList<>(List.of(new TrailerWeld(ContainerTrailerFrame.MAIN, BRACKET,
                new Vec3(web(), (frame.top() + frame.bottom()) / 2, legs.along() + legs.half() - 0.1))));
        for (final int way : List.of(1, -1)) {
            all.add(new TrailerWeld(BRACKET, way > 0 ? AHEAD : BEHIND, new Vec3(BOTTOM_OUT, FOOT, legs.along()
                    + way * legs.half())));
            all.add(new TrailerWeld(TrailerBeams.STRAP, way > 0 ? AHEAD : BEHIND, new Vec3(TOP_OUT, under,
                    legs.along() + way * (legs.half() + SPREAD - 0.1))));
        }
        return all;
    }

    /** The hole for the shaft, round its place seen from the side. */
    List<Spot> hole() {
        return new Outlines(ROUND).circle(new Spot(frame.legs().along(), frame.legs().shaft()), HOLE);
    }

    private TrailerPiece bracket() {
        final LandingLegs legs = frame.legs();
        final double thick = thick(new FrameParts.LegBracket());
        final double high = frame.top() - frame.beam().flange();
        final double over = frame.bottom() + frame.beam().flange();
        final double from = legs.along() - legs.half();
        final double to = legs.along() + legs.half();
        final double far = legs.bracket() - thick;
        final List<Spot> side = List.of(new Spot(INNER, LOW), new Spot(far, LOW), new Spot(far, high),
                new Spot(web(), high), new Spot(web(), over), new Spot(INNER, over));
        final Slabs slabs = new Slabs();
        return new TrailerPiece(BRACKET, new FrameParts.LegBracket(), true,
                slabs.across(slabs.oblong(from, to, LOW, high), List.of(hole()), far, legs.bracket()),
                slabs.along(side, List.of(), from, from + thick), slabs.along(side, List.of(), to - thick, to));
    }

    /** One of the strips, its top cut level under the beam's strap, its foot upright against the bracket. */
    private TrailerPiece strut(final String name, final int way) {
        final LandingLegs legs = frame.legs();
        final double thick = thick(new FrameParts.LegStrut());
        final double top = under();
        final double length = Math.hypot(SPREAD, top - FOOT);
        final double at = legs.along() + way * legs.half();
        final double out = at + way * SPREAD;
        final List<Spot> drawn = List.of(new Spot(at, FOOT), new Spot(out, top),
                new Spot(out - way * thick * length / (top - FOOT), top), new Spot(at, FOOT + thick * length / SPREAD));
        return new TrailerPiece(name, new FrameParts.LegStrut(), true, leaning(new Slabs().across(drawn,
                BOTTOM_OUT - WIDE / 2, BOTTOM_OUT + WIDE / 2), (TOP_OUT - BOTTOM_OUT) / (top - FOOT)));
    }

    /** {@code straight} with what is higher than a strut's foot put further out, by {@code way}. */
    private Mesh leaning(final Mesh straight, final double way) {
        return new Mesh(straight.points().stream().map(p -> new Vec3(p.x() + way * (p.y() - FOOT), p.y(), p.z()))
                .toList(), straight.facings().stream().map(f -> new Vec3(f.x(), f.y() - way * f.x(), f.z()).unit())
                .toList(), straight.corners());
    }

    /** How high the underside of the strap under the beam is there. */
    private double under() {
        return frame.bottom() - thick(new FrameParts.NeckStrap());
    }

    /** How far out the outer face of the beam's web is. */
    private double web() {
        return frame.out() + new TrailerBeams(frame).web() / 2;
    }

    private double thick(final Leaf<?> kind) {
        return frame.thick().of(kind);
    }
}
