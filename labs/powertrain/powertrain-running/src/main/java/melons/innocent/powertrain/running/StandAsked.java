package melons.innocent.powertrain.running;

/**
 * What is asked of an engine on a test stand.
 *
 * @param on       whether it is to run
 * @param throttle how far the pedal is down, nought to one
 * @param braking  how many of its cylinders its own brake is to be on in, a share of one; heeded with the throttle shut
 * @param load     what the stand puts on it
 */
public record StandAsked(boolean on, double throttle, double braking, StandLoad load) {

    public StandAsked {
        if (!(throttle >= 0 && throttle <= 1 && braking >= 0 && braking <= 1)) {
            throw new IllegalArgumentException("shares of one: " + throttle + ", " + braking);
        }
    }

    /** Off, and let be. */
    public StandAsked() {
        this(false, 0, 0, new StandLoad());
    }
}
