package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.Load;

/**
 * A vehicle as what a gearbox turns, for as long as its brakes, its transfer case and the road under it are as they
 * are.
 *
 * @param vehicle the vehicle
 * @param last    how many times the gearbox's last shaft turns to its wheels' once
 * @param brake   how far its wheels' brakes are on, nought to one
 * @param slope   how many metres the road rises in each metre along; less than nought falling
 */
public record Haul(Vehicle vehicle, double last, double brake, double slope) implements Load {

    private static final double FALLS = 9.81;
    private static final double MINUTE = 60 / (2 * Math.PI);

    public Haul {
        if (!(last > 0 && brake >= 0 && brake <= 1 && Math.abs(slope) < 1)) {
            throw new IllegalArgumentException("a gear, and shares of one: " + last + ", " + brake + ", " + slope);
        }
    }

    /** How hard the road pulls it back for rising, in newtons. */
    private double climbs() {
        return heavy() * FALLS * slope / Math.sqrt(1 + slope * slope);
    }

    @Override
    public double heavy() {
        return vehicle.road().mass();
    }

    @Override
    public double by(final double ratio) {
        return ratio * last / vehicle.wheel();
    }

    @Override
    public double turned(final double speed, final double ratio) {
        return speed * by(ratio) * MINUTE;
    }

    @Override
    public double pushes(final double pull, final double ratio) {
        return pull * by(ratio) * (pull > 0 ? vehicle.passes() : 1 / vehicle.passes());
    }

    /** As its tyres let it. */
    @Override
    public double gripped(final double pushes) {
        return Math.clamp(pushes, -vehicle.road().holds(), vehicle.road().holds());
    }

    @Override
    public double against(final double speed) {
        return vehicle.road().against(speed) + climbs();
    }

    /**
     * Moved by what pushes it, against the air and the hill, slowed by what only ever slows it, and kept from rolling
     * back. Its tyres push it no harder than they hold, however hard they are turned.
     */
    @Override
    public double moved(final double speed, final double pushes, final double moves, final double seconds) {
        final Road road = vehicle.road();
        final double back = road.air(speed) + climbs();
        final double slows = road.rolls() + brake * vehicle.brakes();
        final double most = speed + (road.holds() - back) / road.mass() * seconds;
        final double least = speed - (road.holds() + back) / road.mass() * seconds;
        final double freely = Math.clamp(speed + (pushes - back) / moves * seconds, least, most);
        return Math.max(0, freely - slows / moves * seconds);
    }

    /** All, but near as fast as the vehicle is let go. */
    @Override
    public double lets(final double speed) {
        return Math.clamp(vehicle.fastest() - speed, 0, 1);
    }
}
