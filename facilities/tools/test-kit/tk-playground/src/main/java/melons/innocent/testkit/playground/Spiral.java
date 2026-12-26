package melons.innocent.testkit.playground;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Round;

import java.util.ArrayList;
import java.util.List;

/**
 * Station 21: a spiral ramp of two turns with a parapet to each side, and single planks from it to towers standing
 * round it, each narrower than the one before and each leaving through an opening in the outer parapet. A figure goes
 * up the ramp and down it, off it over each plank and back, and into the parapet itself.
 *
 * @param along how far along the spiral's middle is
 */
record Spiral(double along) {

    /** The ramp: how far out its middle line is, how far to each side it reaches, its turns, its climb and depth. */
    private static final double RADIUS = 900;
    private static final double HALF = 150;
    private static final double TURNS = 2;
    private static final double CLIMBS = 400;
    private static final double DEEP = 25;
    private static final double THICK = 20;
    private static final double TALL = 110;
    /** How far a parapet laps over the deck it stands on, outward and under it, so the two are told apart. */
    private static final double LAP = 2;
    /** A plank's depth, how far it is let into the ramp's edge, and how much wider than it its opening is each side. */
    private static final double PLANK = 8;
    private static final double LET_IN = 5;
    private static final double CLEAR = 35;
    private static final double TOWER = 300;
    /** How far apart the spots a lane goes by are, in degrees round, and how far from a plank one comes to it. */
    private static final double STEP = 10;
    private static final double BEFORE = 300;

    /**
     * A plank off the ramp: how many quarters of a turn up it leaves, how wide it is, and how long.
     */
    private record Bridge(int quarters, double wide, double far) {

        String name() {
            return "a plank " + (int) wide + " cm wide, " + (int) (far / 100) + " m long";
        }
    }

    /** The planks, the lowest first. The last goes out over the first's tower. */
    private List<Bridge> bridges() {
        return List.of(new Bridge(2, 100, 400), new Bridge(3, 60, 500), new Bridge(4, 45, 400), new Bridge(5, 30, 600),
                new Bridge(6, 20, 900));
    }

    private Round line() {
        return new Round(new Spot(0, 0, along), RADIUS, 180, TURNS, CLIMBS);
    }

    /** How far along the ramp {@code quarters} of a turn are. */
    private double far(final double quarters) {
        return quarters * Math.PI / 2 * RADIUS;
    }

    /** The spot so far along the ramp, so far out from its middle line, and so far over it. */
    private Spot at(final double far, final double out, final double over) {
        final Spot on = line().at(far);
        final Spot way = new Spot(on.across(), 0, on.along() - along).unit();
        return on.plus(way.times(out)).plus(new Spot(0, over, 0));
    }

    List<Lane> lanes() {
        final List<Lane> lanes = new ArrayList<>();
        final List<Spot> round = new ArrayList<>(List.of(new Spot(500, 0, along - RADIUS)));
        for (double degrees = STEP; degrees <= TURNS * 360 - STEP; degrees += STEP) {
            round.add(at(far(degrees / 90), 0, 0));
        }
        final Lane up = new Lane("21 up the spiral", pieces(), round, figure -> Outcome.WALKED);
        lanes.add(up);
        lanes.add(up.back("21 down the spiral", figure -> Outcome.WALKED));
        lanes.add(new Lane("21 into the spiral's parapet", List.of(), at(far(3.5), -60, 0),
                at(far(3.5), HALF - THICK / 2, TALL), figure -> figure.riser(TALL)));
        final Spot top = at(far(3.5), HALF - THICK / 2, TALL);
        lanes.add(new Lane("21 off the spiral's parapet onto the ramp", List.of(), top, at(far(3.5), -60, 0),
                figure -> figure.off(figure.riser(-TALL))));
        lanes.add(new Lane("21 off the spiral's parapet to the outside", List.of(), top, at(far(3.5), 3 * HALF, 0),
                figure -> figure.off(Outcome.FELL)));
        for (final Bridge bridge : bridges()) {
            final double far = far(bridge.quarters());
            final Lane out = new Lane("21 off the spiral over " + bridge.name(), List.of(), List.of(
                    at(far - BEFORE, 0, 0), at(far, 0, 0), at(far, HALF, 0),
                    at(far, HALF + bridge.far() + TOWER / 2, 0)), figure -> figure.plank(bridge.wide()));
            lanes.add(out);
            lanes.add(out.back("21 back to the spiral over " + bridge.name(),
                    figure -> figure.plank(bridge.wide())));
        }
        return lanes;
    }

    private List<Piece> pieces() {
        final Round line = line();
        final List<Piece> pieces = new ArrayList<>();
        pieces.add(new Piece.Along("21 spiral", new Laid(line, 0, line.length(), -HALF, HALF, -DEEP, 0),
                Made.ASPHALT));
        // it turns to its right, so its middle is to its right and its outside to its left
        pieces.add(new Piece.Along("21 spiral, inner parapet", new Laid(line, 0, line.length(), HALF - THICK,
                HALF + LAP, -DEEP - LAP, TALL), Made.CONCRETE));
        double from = 0;
        int part = 1;
        for (final Bridge bridge : bridges()) {
            final double open = bridge.wide() / 2 + CLEAR;
            pieces.add(outer(part++, from, far(bridge.quarters()) - open));
            from = far(bridge.quarters()) + open;
            pieces.add(box("21 " + bridge.name(), bridge, HALF - LET_IN, HALF + bridge.far(), bridge.wide() / 2, PLANK,
                    Made.TIMBER));
            pieces.add(box("21 tower of " + bridge.name(), bridge, HALF + bridge.far(), HALF + bridge.far() + TOWER,
                    TOWER / 2, line.at(far(bridge.quarters())).up(), Made.CONCRETE));
        }
        pieces.add(outer(part, from, line.length()));
        return pieces;
    }

    private Piece outer(final int part, final double from, final double to) {
        return new Piece.Along("21 spiral, outer parapet " + part, new Laid(line(), from, to, -HALF - LAP,
                THICK - HALF, -DEEP - LAP, TALL), Made.CONCRETE);
    }

    /** A box standing out from the ramp at a plank, from so far out to so far, so far to each side and so deep. */
    private Piece box(final String name, final Bridge bridge, final double near, final double further,
                      final double half, final double deep, final Made made) {
        final double far = far(bridge.quarters());
        final Spot one = at(far, near, -deep);
        final Spot other = at(far, further, 0);
        final boolean across = bridge.quarters() % 2 == 1;
        final Spot wide = across ? new Spot(0, 0, half) : new Spot(half, 0, 0);
        return new Piece.Block(name, new Bounds(new Spot(Math.min(one.across(), other.across()), one.up(),
                Math.min(one.along(), other.along())).minus(wide), new Spot(Math.max(one.across(), other.across()),
                other.up(), Math.max(one.along(), other.along())).plus(wide)), made);
    }
}
