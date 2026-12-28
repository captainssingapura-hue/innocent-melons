package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.Gearboxes;

import java.util.OptionalDouble;

/**
 * A vehicle but for what drives it: all there is of it from behind the gearbox to the road. It says nothing of any
 * engine or gearbox, so whichever is put in it, it is this one still.
 *
 * @param last    how many times its propeller shaft turns to its wheels' once; nothing said, where it takes the axles
 *                that go with whatever gearbox it is given
 * @param low     how many times more its transfer case's low has that turn; one, where it has none
 * @param wheel   how far round its wheels roll, in metres
 * @param road    what its wheels have to move, on the level
 * @param brakes  how hard its wheels' brakes hold it, all the way on, in newtons
 * @param passes  how much of what goes into its gearbox comes out at the wheels, a share of one
 * @param fastest how fast it is let go, in metres a second; without end, where nothing stops it
 */
public record Vehicle(OptionalDouble last, double low, double wheel, Road road, double brakes, double passes,
                      double fastest) {

    private static final double MINUTE = 60 / (2 * Math.PI);

    public Vehicle {
        if (!(last.orElse(1) > 0 && low >= 1 && wheel > 0 && brakes > 0 && passes > 0 && passes <= 1 && fastest > 0)) {
            throw new IllegalArgumentException("wheels that are turned: " + last + ", " + low + ", " + wheel + ", "
                    + passes);
        }
    }

    /** One with no transfer case, and nothing to stop it going as fast as it can. */
    public Vehicle(final OptionalDouble last, final double wheel, final Road road, final double brakes,
                   final double passes) {
        this(last, 1, wheel, road, brakes, passes, Double.POSITIVE_INFINITY);
    }

    /** The same with {@code other} to move. */
    public Vehicle on(final Road other) {
        return new Vehicle(last, low, wheel, other, brakes, passes, fastest);
    }

    /** Its axles' own gear, {@code box} in it. */
    public double last(final Gearboxes box) {
        return last.orElse(box.axles());
    }

    /**
     * It as what {@code box} turns, {@code axles} driven: its brakes {@code brake} on, nought to one, on a road rising
     * {@code slope} metres in each metre along.
     */
    public Haul behind(final Gearboxes box, final Axles axles, final double brake, final double slope) {
        return new Haul(this, last(box) * (axles == Axles.LOW ? low : 1), brake, slope);
    }

    /** How fast its wheels turn at {@code speed}, in turns a minute; less than nought going backward. */
    public double wheels(final double speed) {
        return speed / wheel * MINUTE;
    }
}
