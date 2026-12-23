package melons.innocent.glm.drive;

/**
 * A cruise control: set at the speed it goes, it works the throttle to hold that speed; raised or lowered five at a
 * time, let go at a touch of the brake. Stepped with the vehicle it is in.
 */
public final class Cruise {

    /** The slowest it holds, a step of its speed, and how hard it works the throttle. */
    private static final double SLOWEST = 20;
    private static final double STEP = 5;
    private static final double PULL = 0.08;
    private static final double GATHER = 0.02;
    private static final double GATHERED = 20;

    private double held = -1;
    private double gathered;

    /** The throttle with it, {@code seconds} on at {@code kmh}: what the driver asks, or its own where that is more. */
    public double throttle(final Driver driver, final double kmh, final double seconds) {
        if (driver.cruise()) {
            held = held > 0 || kmh < SLOWEST ? -1 : kmh;
            gathered = 0;
        }
        if (held > 0 && driver.brake() > 0.05) {
            held = -1;
        }
        if (held <= 0) {
            return driver.throttle();
        }
        held = Math.max(SLOWEST, held + (driver.faster() ? STEP : 0) - (driver.slower() ? STEP : 0));
        gathered = Math.clamp(gathered + (held - kmh) * seconds, -GATHERED, GATHERED);
        return Math.max(driver.throttle(), Math.clamp(PULL * (held - kmh) + GATHER * gathered + 0.15, 0, 1));
    }

    /** The speed it holds, in kilometres an hour; below nought when it is not set. */
    public double speed() {
        return held;
    }
}
