package melons.innocent.rack.loads;

import melons.innocent.extended.travel.Springing;

import java.util.function.DoubleFunction;

/**
 * One of a vehicle's axles, as heavy as it stands empty and level: what each of its wheels carries, what hangs on the
 * wheel's side of the springs, how the springs push back, and how stiff a tyre is.
 *
 * @param out      how far each wheel is from the vehicle's middle, in centimetres
 * @param along    how far ahead of the front axle; behind it, less than nought
 * @param carries  what each wheel carries, in kilograms
 * @param unsprung how much of that is the wheel, its brake and all that goes up and down with it
 * @param tyre     how stiff a tyre is, in newtons to the centimetre
 * @param springs  its springs, by how hard each wheel is pushed down standing, in newtons
 */
public record Axle(double out, double along, double carries, double unsprung, double tyre,
                   DoubleFunction<Springing> springs) {

    /** How hard a kilogram presses, in newtons. */
    static final double G = 9.81;

    public Axle {
        if (!(out > 0 && unsprung > 0 && carries > unsprung && tyre > 0 && springs != null)) {
            throw new IllegalArgumentException("an axle that carries more than itself: " + carries + ", " + unsprung);
        }
    }

    /** How far each of its tyres is pressed in, standing empty and level, in centimetres. */
    public double pressed() {
        return carries * G / tyre;
    }

    /** How hard its springs push each of its wheels down, standing empty and level, in newtons. */
    public double standing() {
        return sprung() * G;
    }

    /** What each of its springs' ends carries of the body, in kilograms. */
    double sprung() {
        return carries - unsprung;
    }

    /** How it pushes back, standing as it does. */
    Springing springing() {
        return springs.apply(standing());
    }
}
