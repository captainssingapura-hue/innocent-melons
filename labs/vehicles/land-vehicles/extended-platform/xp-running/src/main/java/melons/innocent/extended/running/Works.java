package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Motor;

/**
 * All of a vehicle that makes it go, as figures.
 *
 * @param motor     its engine
 * @param converter its torque converter
 * @param gearing   its gears
 * @param wheel     how high its axles are over the road, in metres, which is how far round its wheels roll
 * @param fastest   how fast it is let go, in metres a second
 * @param brakes    how hard its brakes hold it, all the way on, in newtons
 */
public record Works(Motor motor, Converter converter, Gearing gearing, double wheel, double fastest, double brakes)
        implements MakesGo {

    /** How long a step is cut into for its sums, at most, in seconds. */
    private static final double FINE = 1.0 / 960;
    private static final double MINUTE = 60;

    public Works {
        if (!(wheel > 0 && fastest > 0 && brakes > 0)) {
            throw new IllegalArgumentException("wheels, and brakes on them: " + wheel + ", " + brakes);
        }
    }

    @Override
    public Going parked() {
        return new Going();
    }

    @Override
    public Going stepped(final Moment was, final Driver driver, final Road road, final double seconds) {
        final Stepping stepping = new Stepping(this, new Changing(this).changed(was.going(), driver, road, seconds),
                road);
        final int times = Math.max(1, (int) Math.ceil(seconds / FINE - 1e-9));
        for (int k = 0; k < times; k++) {
            stepping.on(driver, seconds / times);
        }
        return stepping.going();
    }

    @Override
    public double wheels(final double speed) {
        return speed / (2 * Math.PI * wheel) * MINUTE;
    }

    @Override
    public double propeller(final double speed) {
        return wheels(speed) * gearing.last();
    }

    /** How fast the gearbox's first shaft turns at {@code speed}, {@code ratio} in, {@code axles} driven. */
    public double turbine(final double speed, final double ratio, final Axles axles) {
        return wheels(speed) * ratio * gearing.behind(axles);
    }
}
