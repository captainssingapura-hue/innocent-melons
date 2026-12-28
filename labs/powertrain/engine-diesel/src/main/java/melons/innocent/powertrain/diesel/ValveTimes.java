package melons.innocent.powertrain.diesel;

/**
 * When a cylinder's inlet or exhaust valves are open and how far, counted in degrees of crank from its firing, at the
 * top of its compression: lifted smoothly from shut to the most half way, and down again.
 *
 * @param opens when they leave their seats
 * @param shuts when they are back on them
 * @param most  how far they are lifted at the most
 */
public record ValveTimes(double opens, double shuts, double most) {

    /** How many degrees of crank all four strokes are. */
    static final double CYCLE = 720;

    /** How far they are lifted {@code since} degrees after their cylinder fired. */
    public double lift(final double since) {
        final double from = since - (opens + shuts) / 2;
        final double off = Math.abs(from - CYCLE * Math.rint(from / CYCLE));
        final double half = (shuts - opens) / 2;
        return off >= half ? 0 : most * (1 + Math.cos(Math.PI * off / half)) / 2;
    }
}
