package melons.innocent.bodyshop.spec;

/**
 * What a truck is steered by, as far as it is in the cab, said as figures, in the cab's own frame, in centimetres, as
 * if it were on the right; it is on the left. The wheel as far round as the reference's maker sells it, 45 cm; the rest
 * is chosen. Its column ends short of the front wall: the joints from there on to the steering gear are not here yet.
 *
 * @param middle the middle of its wheel
 * @param tilt   how far the wheel is tipped up from level toward the driver, in degrees
 * @param round  how far round the wheel is outside
 * @param grip   how far round its rim is
 * @param spoke  how wide a spoke is
 * @param hub    how far round its hub is, and how long
 * @param pad    how far round the pad over that is, and how thick
 * @param shaft  how far round its shaft is, and how far down that ends
 * @param column its column
 * @param shroud the case round that
 * @param stalk  a lever out of that: how far round, how far out it ends, how far down it is
 * @param clamp  what the column is hung by: how far off its middle, how far down it begins and ends
 */
public record SteeringLines(Place middle, double tilt, double round, double grip, double spoke, Rod hub, Rod pad,
                            Rod shaft, Tube column, Tube shroud, Rod stalk, Tube clamp) {

    /**
     * Something round, or as good as.
     *
     * @param round how far round
     * @param to    how far it reaches
     */
    public record Rod(double round, double to) {
    }

    /**
     * Something round the shaft.
     *
     * @param round how far off that its outside is
     * @param from  how far down it begins
     * @param to    and ends
     */
    public record Tube(double round, double from, double to) {
    }

    /** That with the middle of its wheel at {@code middle}. */
    SteeringLines(final Place middle) {
        this(middle, 30, 22.5, 1.5, 2.6, new Rod(3, 4), new Rod(7.5, 2.2), new Rod(1.1, 50), new Tube(2.6, 7, 44),
                new Tube(5, 6, 20), new Rod(0.8, 19), new Tube(2.65, 22, 34));
    }

    /** The place {@code down} the shaft from the wheel's middle, {@code out} and {@code ahead} square to it. */
    public Place at(final double out, final double down, final double ahead) {
        final double turn = Math.toRadians(tilt);
        return middle.plus(new Place(out, ahead * Math.sin(turn) - down * Math.cos(turn),
                ahead * Math.cos(turn) + down * Math.sin(turn)));
    }
}
