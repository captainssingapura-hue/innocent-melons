package melons.innocent.bodyshop.spec;

/**
 * What a truck's driver has their feet on, said as figures, in the cab's own frame, in centimetres, as if it were on
 * the right; it is on the left. Two pedals hung from the cowl beam, as the gearbox works its clutch itself: on the
 * accelerator a foot lies with its heel where the driver's place has that, and the brake is nearer them. All chosen;
 * the standards that say where pedals go are for cars.
 *
 * @param heel        where the heel is that is on the accelerator
 * @param slope       how steep a foot on that lies, in degrees
 * @param pivot       where the rod is that the pedals turn on: its outer end, how high, how far along
 * @param in          how far out its inner end is
 * @param rod         how far round it is
 * @param cheek       how far out the inner one of its bracket's cheeks is; the outer one is at its outer end
 * @param accelerator the right one
 * @param brake       the left one
 * @param rest        the slope the left foot rests on
 */
public record PedalLines(Place heel, double slope, Place pivot, double in, double rod, double cheek,
                         Pedal accelerator, Pedal brake, Rest rest) {

    /**
     * A pedal.
     *
     * @param out    how far out its middle is
     * @param wide   how wide its pad is
     * @param from   how far up along the foot that begins
     * @param to     and ends
     * @param nearer how far nearer the driver than a foot on the accelerator it is
     */
    public record Pedal(double out, double wide, double from, double to, double nearer) {
    }

    /**
     * A slope to rest a foot on.
     *
     * @param in   how far out its inner side is
     * @param out  and its outer
     * @param from how far along its foot is
     * @param to   and its top; it rises as much
     */
    public record Rest(double in, double out, double from, double to) {
    }

    /** Those for a heel at {@code heel}. */
    PedalLines(final Place heel) {
        this(heel, 50, new Place(74.5, 61, 143), 53.5, 0.8, 62, new Pedal(57, 5.6, 11, 26, 0),
                new Pedal(70, 9, 15.5, 23, 4), new Rest(80, 91, 126, 140));
    }

    /** The place {@code up} along a foot from its heel and {@code under} its sole. */
    public Place at(final double up, final double under) {
        final double turn = Math.toRadians(slope);
        return heel.plus(new Place(0, up * Math.sin(turn) - under * Math.cos(turn),
                up * Math.cos(turn) + under * Math.sin(turn)));
    }
}
