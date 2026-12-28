package melons.innocent.powertrain.gearing;

/**
 * What is asked of an engine with a gearbox behind it, by whoever drives. What brakes there are on what they turn is
 * that's own affair ({@link Load}).
 *
 * @param on       whether the engine is to run
 * @param throttle how far the pedal is down, nought to one
 * @param braking  how many of the engine's cylinders its own brake is to be on in, a share of one; heeded with the
 *                 throttle shut
 * @param gear     the gear it is to be in, where whoever drives says so; nought, where that is left to the gearbox
 */
public record HaulAsked(boolean on, double throttle, double braking, int gear) {

    public HaulAsked {
        if (!(throttle >= 0 && throttle <= 1 && braking >= 0 && braking <= 1 && gear >= 0)) {
            throw new IllegalArgumentException("shares of one: " + throttle + ", " + braking);
        }
    }

    /** Its gears left to the gearbox. */
    public HaulAsked(final boolean on, final double throttle, final double braking) {
        this(on, throttle, braking, 0);
    }

    /** Off. */
    public HaulAsked() {
        this(false, 0, 0);
    }
}
