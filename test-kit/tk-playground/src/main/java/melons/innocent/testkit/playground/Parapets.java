package melons.innocent.testkit.playground;

import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Straight;

import java.util.ArrayList;
import java.util.List;

/**
 * Station 7: parapets. Thin walls across a lane, with the ground behind or a drop; and decks that climb across the
XXA parapet that slopes is where today's walk was found hanging by its shoulder, so there are three slopes of it.
 *
 * @param along where the station begins
 */
record Parapets(double along) {

    private static final double APART = 500;
    private static final double END = 500;
    private static final double HIGH = 300;
    /** A climbing deck: how long, how far to each side, how deep, how high its low end is; and its parapet. */
    private static final double LONG = 900;
    private static final double HALF = 150;
    private static final double DEEP = 25;
    private static final double LOW = 100;
    private static final double THICK = 20;
    private static final double TALL = 110;
    /** How far a parapet laps over the deck it stands on, outward and under it, so the two are told apart. */
    private static final double LAP = 2;

    List<Lane> lanes() {
        final List<Lane> lanes = new ArrayList<>();
        final int[] highs = {60, 110, 160};
        for (int lane = 0; lane < highs.length; lane++) {
            final int high = highs[lane];
            lanes.add(new Laying("7 parapet " + high + " cm", (lane - 1.5) * APART, along, 0).level(END).wall(high)
                    .lane(figure -> figure.riser(high)));
        }
        lanes.add(new Laying("7 parapet 110 cm at a roof's edge", 1.5 * APART, along, HIGH).level(END).wall(TALL)
                .lane(figure -> figure.riser(TALL)));
        final int[] percents = {8, 20, 40};
        for (int deck = 0; deck < percents.length; deck++) {
            lanes.addAll(sloping(percents[deck], (deck - 1) * (LONG + APART)));
        }
        return lanes;
    }

    /** A deck climbing so many in a hundred to the right, its middle so far {@code across}, and its parapet. */
    private List<Lane> sloping(final int percent, final double across) {
        final String sloping = " parapet sloping " + percent + "%";
        final Straight line = new Straight(new Spot(across - LONG / 2, LOW, along + 2 * END), 90, LONG,
                percent / 100.0);
        // to the right of a line that goes across is back toward where the lanes come from: its far side is its left
        final List<Piece> pieces = List.of(new Piece.Along("7" + sloping + ", deck",
                        new Laid(line, 0, LONG, -HALF, HALF, -DEEP, 0), Made.ASPHALT),
                new Piece.Along("7" + sloping, new Laid(line, 0, LONG, -HALF - LAP, THICK - HALF,
                        -DEEP - LAP, TALL),
                        Made.CONCRETE));
        final double top = THICK / 2 - HALF;
        final Lane up = new Lane("7 up along the top of a" + sloping, List.of(), at(line, 150, top, TALL),
                at(line, LONG - 150, top, TALL), figure -> figure.plank(THICK));
        return List.of(new Lane("7 into a" + sloping, pieces, at(line, LONG / 2, 60, 0),
                        at(line, LONG / 2, top, TALL), figure -> figure.riser(TALL)),
                new Lane("7 brushing along a" + sloping, List.of(), at(line, 150, 0, 0),
                        at(line, LONG - 250, -HALF - 60, 0), figure -> Outcome.WALKED),
                up, up.back("7 down along the top of a" + sloping, figure -> figure.plank(THICK)),
                new Lane("7 off a" + sloping + " onto its deck", List.of(), at(line, LONG / 2, top, TALL),
                        at(line, LONG / 2, 60, 0), figure -> figure.off(figure.riser(-TALL))),
                new Lane("7 off a" + sloping + " to the outside", List.of(), at(line, LONG / 2, top, TALL),
                        at(line, LONG / 2, -3 * HALF, 0), figure -> figure.off(Outcome.FELL)));
    }

    /** The spot so far along {@code line}, so far to its right and so far over it. */
    private Spot at(final Straight line, final double far, final double aside, final double over) {
        final double way = line.heading(far);
        return line.at(far).plus(new Spot(aside * Math.cos(way), over, -aside * Math.sin(way)));
    }
}
