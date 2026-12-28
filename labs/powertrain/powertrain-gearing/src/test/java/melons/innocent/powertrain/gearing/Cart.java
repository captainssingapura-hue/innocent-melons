package melons.innocent.powertrain.gearing;

/**
 * A load to try a gearbox with: so heavy, on wheels, with brakes, on a road that may rise. No vehicle, and none is
 * needed.
 *
 * @param mass   how heavy it is, in kilograms
 * @param wheel  how far round its wheels roll for each radian the gearbox's last shaft turns, in metres
 * @param air    how much air it pushes, in square metres
 * @param rolls  what holds its wheels back rolling, in newtons
 * @param holds  how hard they can push before they slip
 * @param stops  how hard its brakes hold it, all the way on
 * @param passes how much of what goes into the gearbox comes out at its wheels, a share of one
 * @param brake  how far its brakes are on, nought to one
 * @param slope  how many metres its road rises in each metre along
 */
record Cart(double mass, double wheel, double air, double rolls, double holds, double stops, double passes,
            double brake, double slope) implements Load {

    /** The same, its brakes {@code on} and its road rising {@code rises}. */
    Cart with(final double on, final double rises) {
        return new Cart(mass, wheel, air, rolls, holds, stops, passes, on, rises);
    }

    private double blows(final double speed) {
        return 0.6 * air * speed * speed;
    }

    private double climbs() {
        return mass * 9.81 * slope / Math.sqrt(1 + slope * slope);
    }

    @Override
    public double heavy() {
        return mass;
    }

    @Override
    public double by(final double ratio) {
        return ratio / wheel;
    }

    @Override
    public double turned(final double speed, final double ratio) {
        return speed * by(ratio) * 60 / (2 * Math.PI);
    }

    @Override
    public double pushes(final double pull, final double ratio) {
        return pull * by(ratio) * (pull > 0 ? passes : 1 / passes);
    }

    @Override
    public double gripped(final double pushes) {
        return Math.clamp(pushes, -holds, holds);
    }

    @Override
    public double against(final double speed) {
        return blows(speed) + rolls + climbs();
    }

    @Override
    public double moved(final double speed, final double pushes, final double moves, final double seconds) {
        final double freely = speed + (gripped(pushes) - blows(speed) - climbs()) / moves * seconds;
        return Math.max(0, freely - (rolls + brake * stops) / moves * seconds);
    }
}
