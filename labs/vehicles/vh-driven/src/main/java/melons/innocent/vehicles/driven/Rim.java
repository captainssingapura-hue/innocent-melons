package melons.innocent.vehicles.driven;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.gearing.Load;

/**
 * A vehicle's driven wheels as its gearbox feels them: all of them as one, at their rims, going the way it is in gear
 * for. They are light, and spin up quickly where what they stand on lets them; it is the vehicle they push that is
 * heavy, and that is what the gearbox chooses its gears for.
 *
 * @param rims   they
 * @param way    one, going ahead; minus one, going back
 * @param turns  how many times the gearbox's last shaft turns for each metre they go, in radians
 * @param passes how much of what goes into the gearbox comes to them, a share of one
 * @param given  how much of what the engine could give it is let, a share of one
 * @param most   how hard its driver lets the clutch push it, in newtons
 */
record Rim(Drivetrain.Rims rims, int way, double turns, double passes, double given, double most) implements Load {

    private static final double MINUTE = 60 / (2 * Math.PI);

    /** Of no vehicle, for a gearbox not yet in one. */
    Rim() {
        this(new Drivetrain.Rims(0, 1, 0, 0, 1, 0), 1, 1, 1, 1, Double.POSITIVE_INFINITY);
    }

    @Override
    public double heavy() {
        return rims.mass();
    }

    @Override
    public double by(final double ratio) {
        return ratio * turns;
    }

    @Override
    public double turned(final double speed, final double ratio) {
        return speed * by(ratio) * MINUTE;
    }

    @Override
    public double pushes(final double pull, final double ratio) {
        return pull * by(ratio) * (pull > 0 ? passes : 1 / passes);
    }

    @Override
    public double gripped(final double pushes) {
        return Math.min(pushes, most);
    }

    @Override
    public double against(final double speed) {
        return way * rims.against();
    }

    /** As light as they are, held back by what they stand on, their brakes and rolling. */
    @Override
    public double moved(final double speed, final double pushes, final double moves, final double seconds) {
        final double heavy = moves - rims.mass() + rims.heavy();
        final double freely = speed + (gripped(pushes) - way * rims.held()) / heavy * seconds;
        return Math.signum(freely) * Math.max(0, Math.abs(freely) - rims.slows() / heavy * seconds);
    }

    @Override
    public double lets(final double speed) {
        return given;
    }
}
