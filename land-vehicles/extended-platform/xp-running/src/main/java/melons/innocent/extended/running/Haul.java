package melons.innocent.extended.running;

/**
 * What a gearbox on the test stand turns, in place of a vehicle: its axles, its wheels, and all there is of it to move.
 *
 * @param last   how many times its propeller shaft turns to its wheels' once
 * @param wheel  how far round its wheels roll, in metres
 * @param road   what its wheels have to move, on the level
 * @param brakes how hard its wheels' brakes hold it, all the way on, in newtons
 * @param passes how much of what goes into the gearbox comes out at the wheels, a share of one
 */
public record Haul(double last, double wheel, Road road, double brakes, double passes) {

    private static final double FALLS = 9.81;
    private static final double MINUTE = 60 / (2 * Math.PI);

    public Haul {
        if (!(last > 0 && wheel > 0 && brakes > 0 && passes > 0 && passes <= 1)) {
            throw new IllegalArgumentException("wheels that are turned: " + last + ", " + wheel + ", " + passes);
        }
    }

    /** How hard a road rising {@code slope} metres in each metre along pulls it back, in newtons. */
    public double climbs(final double slope) {
        return road.mass() * FALLS * slope / Math.sqrt(1 + slope * slope);
    }

    /** How hard its wheels push for each newton metre at the gearbox's first shaft, {@code ratio} in, nothing lost. */
    public double by(final double ratio) {
        return ratio * last / wheel;
    }

    /** How fast that shaft turns at {@code speed}, in turns a minute. */
    public double turned(final double speed, final double ratio) {
        return speed * by(ratio) * MINUTE;
    }

    /** As hard as {@code pushes}, or as its tyres let it. */
    double gripped(final double pushes) {
        return Math.clamp(pushes, -road.holds(), road.holds());
    }

    /**
     * How fast it goes {@code seconds} on from {@code speed}: moved by what {@code pushes} it, against the air and the
     * hill, slowed by what only ever slows it, and kept from rolling back; {@code moves} heavy, with what turns in it.
     * Its tyres push it no harder than they hold, however hard they are turned.
     */
    double moved(final HaulAsked asked, final double speed, final double pushes, final double moves,
                 final double seconds) {
        final double back = road.air(speed) + climbs(asked.slope());
        final double slows = road.rolls() + asked.brake() * brakes;
        final double most = speed + (road.holds() - back) / road.mass() * seconds;
        final double least = speed - (road.holds() + back) / road.mass() * seconds;
        final double freely = Math.clamp(speed + (pushes - back) / moves * seconds, least, most);
        return Math.max(0, freely - slows / moves * seconds);
    }

    /** What reaches the wheels, as hard as {@code pull} turns that shaft: less pulling, and held back more. */
    double pushes(final double pull, final double ratio) {
        return pull * by(ratio) * (pull > 0 ? passes : 1 / passes);
    }
}
