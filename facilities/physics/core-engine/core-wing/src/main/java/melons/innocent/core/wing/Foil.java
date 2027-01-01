package melons.innocent.core.wing;

/**
 * What a wing is seen cut across, and what the air does to it at any angle, from flying to falling flat: up to some
 * angle it lifts the more the steeper the air comes at it, and is hardly held back; past that the air leaves it, and it
 * is pushed as a plate is. In radians, and in shares of how hard the air would push a plate as large.
 *
 * @param slope how much more it lifts for each radian, with no end to the wing
 * @param zero  at what angle it lifts nothing
 * @param stall how far past that the air leaves it
 * @param drag  how much it is held back at the least
 * @param pitch how it is turned about its quarter, nose up, lifting nothing
 * @param breaks how fast the air may come at it, as a share of how fast sound goes, till it breaks up over it
 * @param slats  how much steeper the air may come at it with what is before it let out, in radians
 */
public record Foil(double slope, double zero, double stall, double drag, double pitch, double breaks,
                   double slats) {

    /** How sharply the air leaves it: the higher, the more all at once. */
    private static final double SHARP = 32;
    /** How much more it is held back for how hard it lifts, squared, and for how far what is hinged to it is turned. */
    private static final double LIFTING = 0.008;
    private static final double TURNED = 0.8;
    /** How what is hinged to it, turned down, turns its nose down. */
    private static final double DOWN = 0.75;
    /** How much sooner the air leaves it for what is hinged to it being turned down. */
    private static final double SOONER = 0.4;
    /** As a plate: how much it lifts at the most, how hard it is held back flat on, and where that is, past quarter. */
    private static final double PLATE = 1.05;
    private static final double FLAT = 1.7;
    private static final double MIDDLE = 0.2;

    /**
     * Lifting, how much sooner the air breaks up; how long before that it begins to hold it back, as a share of how
     * fast sound goes; how sharply it then does; and how far past that it does so more.
     */
    private static final double LIFTED = 0.12;
    private static final double BEGINS = 0.108;
    private static final double SHARPLY = 20;
    private static final double FULL = 0.35;
    /** Its slats are all out with this much of the flaps down. */
    private static final double OUT = 0.25;
    /** It is reckoned to stall no sooner than so steeply. */
    private static final double LEAST = 0.05;

    /** One the air never comes at so fast. */
    public Foil(final double slope, final double zero, final double stall, final double drag, final double pitch) {
        this(slope, zero, stall, drag, pitch, Double.POSITIVE_INFINITY, 0);
    }

    public Foil {
        if (!(slope > 0 && stall > 0 && drag >= 0)) {
            throw new IllegalArgumentException("a wing lifts till it stalls: " + slope + ", " + stall + ", " + drag);
        }
    }

    /**
     * What the air does to it.
     *
     * @param lift  how hard square to the way the air comes
     * @param drag  how hard along that
     * @param pitch how hard it is turned nose up about its quarter, for each metre of its depth
     * @param still how much of the air still keeps to it, of one
     */
    public record Does(double lift, double drag, double pitch, double still) {
    }

    /**
     * The air coming at it from {@code off} under where it points.
     *
     * @param off    that, from less than half round to half round
     * @param turned how much steeper what is hinged to it makes the air seem to come
     * @param ends   how much less steeply it comes, for how hard it lifts, the wing having ends
     * @param flaps  how far the flaps are down, wherever on the wing they are, nought to one
     */
    public Does at(final double off, final double turned, final double ends, final double flaps) {
        final double seems = off + turned - zero;
        final double lifts = slope / (1 + slope * ends) * seems;
        // how steeply the air comes past what it is turned down by the wing itself
        final double comes = off - zero - lifts * ends;
        final double lets = stall + later(flaps) - SOONER * Math.signum(comes) * turned;
        final double still = 1 / (1 + Math.exp(SHARP * (Math.abs(comes) - lets)));
        final double sine = Math.sin(off + turned / 2);
        final double plate = PLATE * Math.sin(2 * off + turned);
        final double held = drag + LIFTING * lifts * lifts + TURNED * turned * turned + lifts * lifts * ends;
        return new Does(still * lifts + (1 - still) * plate, still * held + (1 - still) * (drag + FLAT * sine * sine),
                still * (pitch - DOWN * turned) - (1 - still) * MIDDLE * FLAT * sine * Math.abs(Math.cos(off)), still);
    }

    /** How much more it is held back, the air coming so fast, as a share of how fast sound goes, and it lifting so. */
    double broken(final double fast, final double lift) {
        final double past = Math.clamp(fast - (breaks - LIFTED * Math.abs(lift) - BEGINS), 0, FULL);
        return SHARPLY * past * past * past * past;
    }

    /**
     * How near the air is to leaving it, coming at it so: nought, it comes straight; one, it has half left it.
     *
     * @param off    as {@link #at} has it
     * @param turned and so
     * @param ends   and so
     * @param flaps  and so
     */
    double nears(final double off, final double turned, final double ends, final double flaps) {
        final double comes = off - zero - slope / (1 + slope * ends) * (off + turned - zero) * ends;
        return Math.max(0, comes) / Math.max(LEAST, stall + later(flaps) - SOONER * turned);
    }

    private double later(final double flaps) {
        return slats * Math.min(1, flaps / OUT);
    }
}
