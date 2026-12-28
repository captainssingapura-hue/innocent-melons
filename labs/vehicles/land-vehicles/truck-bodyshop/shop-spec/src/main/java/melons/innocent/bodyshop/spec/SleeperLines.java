package melons.innocent.bodyshop.spec;

import melons.innocent.frame.truck.spec.CabKind;

import java.util.List;

/**
 * Where the bars of the box behind a cab to sleep in run, their middle lines, in the cab's own frame, in centimetres.
 * How long it is is its maker's, its roof and the places of its window and its locker's door are off the maker's side
 * drawing; the rest is chosen.
 *
 * @param length how far behind a day cab's back it ends
 * @param across how far along its floor's crossmembers are, but for the back one
 * @param side   how far along the post in its side is
 * @param waist  how high the rail under its window is
 * @param roof   its roof's outside
 * @param bends  how far along the rail at the edge of that bends, from the back
 * @param bows   how far along the bows under it are, but for the back one
 * @param beams  how high the beams across its back are
 * @param seat   how far out the seat is that its springs bear
 * @param size   how big its bars are that a day cab has none of
 */
public record SleeperLines(double length, List<Double> across, double side, double waist, RaisedRoof roof,
                           List<Double> bends, List<Double> bows, List<Double> beams, double seat, Sizes size) {

    /**
     * How big they are, outside.
     *
     * @param corner   a corner post
     * @param side     a side post
     * @param waist    a waist rail
     * @param post     a roof post
     * @param shoulder a shoulder rail
     */
    public record Sizes(BoxSection corner, BoxSection side, BoxSection waist, BoxSection post, BoxSection shoulder) {
    }

    public SleeperLines {
        across = List.copyOf(across);
        bends = List.copyOf(bends);
        bows = List.copyOf(bows);
        beams = List.copyOf(beams);
    }

    /** The 60 in one's, its roof raised. */
    SleeperLines() {
        this(CabKind.SLEEPER.longer(), List.of(-36.0, -80.0), -28, 57, new RaisedRoof(),
                List.of(-62.0, -10.0, 33.0, 60.0, 80.0), List.of(-77.0, -28.0, 15.0, 52.0), List.of(84.0, 175.0),
                25.5, new Sizes(new BoxSection(8, 8), new BoxSection(8, 6), new BoxSection(5, 5),
                        new BoxSection(8, 8), new BoxSection(8, 6)));
    }
}
