package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * Where the beams across over the floor run, in centimetres. All estimated but for how far ahead the glass is.
 *
 * @param cowl     the beam at the windscreen's foot
 * @param header   the one over it
 * @param bows     how far along each roof bow is, the back one first
 * @param arch     how the bows arch
 * @param backBeam how high the beam under the back windows is
 */
public record CrossLines(Bowed cowl, Bowed header, List<Double> bows, Bowed arch, double backBeam) {

    /**
     * A beam straight across its middle and bent toward its ends.
     *
     * @param up   how high it is at its ends
     * @param side how far along, there
     * @param half how far out it bends
     * @param by   how much further ahead it is between, or, for a bow, how much higher
     */
    public record Bowed(double up, double side, double half, double by) {
    }

    public CrossLines {
        bows = List.copyOf(bows);
    }

    /** The day cab's. */
    CrossLines() {
        this(new Bowed(82, 143, 50, 8), new Bowed(167, 99, 45, 17), List.of(4.0, 15.0, 57.0),
                new Bowed(167, 0, 50, 6), 84);
    }
}
