package melons.innocent.rack.loads;

import java.util.List;
import java.util.stream.Stream;

/**
 * How a vehicle rests on the rack once it has stopped moving.
 *
 * @param up     how far its body is up, over the front axle's place on its middle line, in centimetres
 * @param roll   how far it leans, its right side up, in degrees
 * @param pitch  how far its nose is up, in degrees
 * @param left   its left wheels, from the front
 * @param right  its right ones
 * @param stands how much of it the rack's stands carry, in kilograms: nothing where it stands free; less than nought
 *               where they hold it down
 */
public record Resting(double up, double roll, double pitch, List<Wheel> left, List<Wheel> right, double stands) {

    /**
     * One wheel.
     *
     * @param load   how hard it presses on its post, in kilograms: what the post's load cell says
     * @param travel how far up it has gone against the body, in centimetres
     */
    public record Wheel(double load, double travel) {

        /** Whether it presses on nothing. */
        public boolean lifted() {
            return load <= 0;
        }
    }

    public Resting {
        left = List.copyOf(left);
        right = List.copyOf(right);
    }

    /** What all its posts carry together, in kilograms. */
    public double posts() {
        return Stream.concat(left.stream(), right.stream()).mapToDouble(Wheel::load).sum();
    }
}
