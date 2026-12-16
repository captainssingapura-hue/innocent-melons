package melons.innocent.singapore.drive;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Turns;
import melons.innocent.road.spec.Lining;

import java.util.List;

/**
 * How a course of a tunnel's panels looks: its colour, a thin dark joint between each panel and the next and between it
 * and the course under it, and a shine. Tunnels' lamps light nothing yet, and it gives a little light of its own for
 * what it would send on of theirs; which it is to lose once they do.
 *
 * @param course the course
 */
record PanelLook(Lining.Course course) {

    /** How wide a joint is, in centimetres, and how much of what is under it shows. */
    private static final double JOINT = 1.5;
    private static final double SHOWN = 0.75;
    private static final Colour DARK = new Colour("#5d605e");
    /** How much light it gives, of its colour. */
    private static final double LIT = 0.3;
    private static final double TIGHT = 40;

    Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Colour colour = new Colour(course.colour());
        final double shine = 0.5 * course.gloss();
        return new Surface(colour, List.of(joint("between panels", at.across(), course.length(), seen.covers()),
                joint("under it", at.up(), course.high(), seen.covers())), new Colour(shine, shine, shine), TIGHT)
                .glowing(colour.scaled(new Real(LIT)));
    }

    private Term joint(final String name, final Real along, final double every, final Real covers) {
        return new Term(name, DARK, new Turns(along.over(every), new Real(1 / every)).pulse(JOINT / every, covers)
                .times(SHOWN), JOINT);
    }
}
