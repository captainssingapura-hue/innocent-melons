package melons.innocent.extended.running;

/**
 * What the driver does at a moment.
 *
 * @param on       whether the engine is to run
 * @param throttle how far the pedal is down, nought to one
 * @param brake    and the brake's
 * @param lever    where the lever is
 * @param asked    a gear up asked for, one; or down, minus one; neither, nought. Only heeded in {@link Lever#M}
 * @param axles    which axles are to be driven
 */
public record Driver(boolean on, double throttle, double brake, Lever lever, int asked, Axles axles) {

    public Driver {
        if (!(throttle >= 0 && throttle <= 1 && brake >= 0 && brake <= 1 && Math.abs(asked) <= 1)) {
            throw new IllegalArgumentException("pedals from up to down, a gear at a time: " + throttle + ", " + brake
                    + ", " + asked);
        }
    }

    /** Nobody at it: parked, the engine off. */
    public Driver() {
        this(false, 0, 0, Lever.P, 0, Axles.REAR);
    }

    /** The same, nothing asked of its gears. */
    public Driver settled() {
        return new Driver(on, throttle, brake, lever, 0, axles);
    }
}
