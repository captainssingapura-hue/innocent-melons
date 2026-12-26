package melons.innocent.extended.running;

/**
 * What is asked of an engine with a gearbox behind it, by whoever drives.
 *
 * @param on       whether the engine is to run
 * @param throttle how far the pedal is down, nought to one
 * @param braking  how many of the engine's cylinders its own brake is to be on in, a share of one; heeded with the
 *                 throttle shut
 * @param brake    how far the wheels' brakes are on, nought to one
 * @param slope    how many metres the road rises in each metre along; less than nought falling
 * @param gear     the gear it is to be in, where whoever drives says so; nought, where that is left to the gearbox
 */
public record HaulAsked(boolean on, double throttle, double braking, double brake, double slope,
                        int gear) {

    public HaulAsked {
        if (!(throttle >= 0 && throttle <= 1 && braking >= 0 && braking <= 1 && brake >= 0 && brake <= 1
                && Math.abs(slope) < 1 && gear >= 0)) {
            throw new IllegalArgumentException("shares of one: " + throttle + ", " + braking + ", " + brake + ", "
                    + slope);
        }
    }

    /** Its gears left to the gearbox. */
    public HaulAsked(final boolean on, final double throttle, final double braking, final double brake,
                     final double slope) {
        this(on, throttle, braking, brake, slope, 0);
    }

    /** Off, its brakes on, on the level. */
    public HaulAsked() {
        this(false, 0, 0, 1, 0);
    }
}
