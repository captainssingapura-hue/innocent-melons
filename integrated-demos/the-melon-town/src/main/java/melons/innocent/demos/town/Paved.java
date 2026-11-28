package melons.innocent.demos.town;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Strip;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;

/**
 * The town's roads as open, smooth surfaces to walk on. A street is three: its carriageway, falling from its crown
 * to each side, and a kerb along each edge, narrow and level, each a surface of its own. They are read from the
 * boxes round the street's pieces: the street runs the way it is longer, its crown is as high as its highest piece,
 * and its kerbs are the narrow pieces along its two edges. The elevated road is three more, each as wide as its deck and falling
 * from its crown: a ramp climbing to the viaduct, the viaduct, and a ramp down.
 *
 * <p>A true copy, to go when the road works say their surfaces: how far over its course's level the road works lay
 * a deck's edge, and that a built thing is set down a little over the ground.
 */
record Paved() {

    /** How far over its course's level the edge of an elevated road's deck lies, the set-down counted, in cm. */
    private static final double OVER = 6.9;
    /** How well a road grips, of one. */
    private static final double GRIP = 1;

    /** A street's surfaces: its carriageway, then its two kerbs. Nothing, of a street with no pieces. */
    List<Walkable> street(final String name, final List<Bounds> boxes) {
        if (boxes.isEmpty()) {
            return List.of();
        }
        Bounds whole = boxes.get(0);
        double crown = Double.NEGATIVE_INFINITY;
        double narrowest = Double.POSITIVE_INFINITY;
        double kerbHigh = 0;
        for (final Bounds box : boxes) {
            whole = whole.and(box);
        }
        final boolean alongAcross = whole.most().across() - whole.least().across()
                > whole.most().along() - whole.least().along();
        final double edge = alongAcross ? whole.least().along() : whole.least().across();
        for (final Bounds box : boxes) {
            final double begins = alongAcross ? box.least().along() : box.least().across();
            final double ends = alongAcross ? box.most().along() : box.most().across();
            crown = Math.max(crown, box.most().up());
            // a kerb is a piece along the street's very edge: the narrowest of those, a painted line being narrower
            if (begins == edge && ends - begins < narrowest) {
                narrowest = ends - begins;
                kerbHigh = box.most().up();
            }
        }
        final double from = alongAcross ? whole.least().across() : whole.least().along();
        final double to = alongAcross ? whole.most().across() : whole.most().along();
        final double low = alongAcross ? whole.least().along() : whole.least().across();
        final double high = alongAcross ? whole.most().along() : whole.most().across();
        final double half = (high - low) / 2 - narrowest;
        final List<Walkable> surfaces = new ArrayList<>();
        surfaces.add(strip(name, alongAcross, from, to, (low + high) / 2, crown, half, Roads.FALL));
        surfaces.add(strip(name + ", its kerb on one side", alongAcross, from, to, low + narrowest / 2, kerbHigh,
                narrowest / 2, 0));
        surfaces.add(strip(name + ", its kerb on the other", alongAcross, from, to, high - narrowest / 2, kerbHigh,
                narrowest / 2, 0));
        return surfaces;
    }

    private Strip strip(final String name, final boolean alongAcross, final double from, final double to,
                        final double middle, final double high, final double half, final double fall) {
        return new Strip(name, new SubWorlds.GenericRoad(),
                alongAcross ? new Spot(from, high, middle) : new Spot(middle, high, from),
                alongAcross ? new Spot(to, high, middle) : new Spot(middle, high, to), half, fall, GRIP);
    }

    /** The elevated road's surfaces: the viaduct, the ramp up to it from the south, and the ramp down to the north. */
    List<Walkable> elevated(final double half) {
        final double low = OVER + Roads.FALL * half;
        final double high = Roads.HIGH + low;
        final double end = Roads.VIADUCT / 2;
        final SubWorlds.GenericElevatedRoad world = new SubWorlds.GenericElevatedRoad();
        return List.of(
                new Strip("elevated road 1", world, new Spot(0, high, -end), new Spot(0, high, end), half,
                        Roads.FALL, GRIP),
                new Strip("elevated road 2", world, new Spot(0, low, -end - Roads.RAMP), new Spot(0, high, -end),
                        half, Roads.FALL, GRIP),
                new Strip("elevated road 3", world, new Spot(0, high, end), new Spot(0, low, end + Roads.RAMP),
                        half, Roads.FALL, GRIP));
    }
}
