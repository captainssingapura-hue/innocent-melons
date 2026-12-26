package melons.innocent.extended.controls;

import java.util.List;

/**
 * A steering wheel said as figures, in centimetres.
 *
 * @param round  how far round it is outside
 * @param grip   how far round its rim is
 * @param dish   how far down its shaft from the rim its spokes' hub is
 * @param spokes its spokes
 * @param hub    its hub
 * @param pad    what is over that
 */
public record WheelLines(double round, double grip, double dish, Spokes spokes, Rod hub, Pad pad) {

    /**
     * Something round, or as good as.
     *
     * @param round how far round
     * @param to    how far it reaches
     */
    public record Rod(double round, double to) {
    }

    /**
     * Its spokes, flat bars out from the hub.
     *
     * @param turns which way each goes, in degrees round from outward, ahead the way it grows
     * @param in    how wide they are at the hub
     * @param out   and at the rim
     */
    public record Spokes(List<Double> turns, double in, double out) {

        public Spokes {
            turns = List.copyOf(turns);
        }
    }

    /**
     * The pad over the hub, pressed for the horn: round, if its corners are as round as it is.
     *
     * @param wide   how far it goes either side of the middle
     * @param high   and how far up and down
     * @param corner how round its corners are
     * @param thick  how thick it is
     */
    public record Pad(double wide, double high, double corner, double thick) {
    }

    /** How far out its rim's inner edge is. */
    public double inner() {
        return round - 2 * grip;
    }
}
