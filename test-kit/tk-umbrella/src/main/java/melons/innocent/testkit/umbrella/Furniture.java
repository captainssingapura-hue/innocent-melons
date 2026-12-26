package melons.innocent.testkit.umbrella;

import com.example.fxsuite.existence.Things;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Furnished;
import melons.innocent.core.working.Rest;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Furniture to rest on, for trying it by itself: a chair, a bench for three and a bed, each made of boxes, of its
 * kind in the tree of things, and saying its places. Each in its own frame: on the floor, its middle over the
 * frame's, a sitter facing ahead; the bed's head toward ahead, and a place to sit on its right-hand edge.
 */
public record Furniture() {

    private static final double SEAT = 46;

    private Umbrella.Fitted box(final double x0, final double x1, final double y0, final double y1, final double z0,
                                final double z1) {
        return new Umbrella.Fitted(new Frame(), new Plain(new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1))));
    }

    /** A place to sit so far across, on a seat's top, the hips so far along, facing ahead. */
    private Rest seat(final String name, final double across, final double along) {
        return new Rest(name, Action.SIT, new Frame(new Spot(across, SEAT, along)));
    }

    /** A seat so wide, on a leg at each corner, with a back. */
    private Map<String, Umbrella.Fitted> seated(final double wide) {
        final double half = wide / 2;
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        parts.put("seat", box(-half, half, SEAT - 4, SEAT, -21, 21));
        parts.put("back", box(-half, half, SEAT, SEAT + 44, -25, -21));
        int leg = 0;
        for (final double x : new double[] {-half, half - 4}) {
            for (final double z : new double[] {-21, 17}) {
                parts.put("leg " + ++leg, box(x, x + 4, 0, SEAT - 4, z, z + 4));
            }
        }
        return parts;
    }

    /** A chair. */
    public Furnished chair() {
        return new Furnished(new Things.Chair(), new Made(seated(46)), List.of(seat("the seat", 0, -4)));
    }

    /** A bench for three. */
    public Furnished bench() {
        return new Furnished(new Things.Bench(), new Made(seated(170)), List.of(seat("the left place", -56, -4), seat(
                "the middle place", 0, -4), seat("the right place", 56, -4)));
    }

    /** A bed: lain on along its middle, its head toward ahead, and sat on at the middle of its right-hand edge. */
    public Furnished bed() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        parts.put("mattress", box(-50, 50, 20, SEAT, -100, 100));
        parts.put("frame", box(-52, 52, 0, 20, -102, 102));
        parts.put("headboard", box(-52, 52, 0, 95, 102, 108));
        // seated on its edge one faces out across it: a frame turned a quarter, whichever way round that is
        final Spot edge = new Spot(40, SEAT, 0);
        final Frame one = new Frame(edge, 90);
        final Frame out = one.outward(new Spot(0, 0, 1)).minus(edge).across() > 0 ? one : new Frame(edge, -90);
        return new Furnished(new Things.Bed(), new Made(parts), List.of(new Rest("its edge", Action.SIT, out),
                new Rest("its length", Action.LIE, new Frame(new Spot(0, SEAT, -8)))));
    }
}
