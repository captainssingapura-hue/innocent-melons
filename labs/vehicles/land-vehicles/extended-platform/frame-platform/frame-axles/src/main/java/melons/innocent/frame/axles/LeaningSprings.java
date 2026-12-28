package melons.innocent.frame.axles;

import melons.innocent.extended.travel.Springing;

import java.util.function.DoubleUnaryOperator;

/**
 * How hard the springs of an axle from wheel to wheel push back. They stand nearer the middle than the wheels, so with
 * one wheel up and the other down they give more than they would under the wheels.
 *
 * @param inward how far out they stand, as a share of how far out the wheels are
 * @param push   how hard one pushes, in newtons, by how far up the axle is there
 */
public record LeaningSprings(double inward, DoubleUnaryOperator push) implements Springing {

    @Override
    public Pushed at(final double left, final double right) {
        final double middle = (left + right) / 2;
        final double leaning = (right - left) / 2 * inward;
        final double one = push.applyAsDouble(middle - leaning);
        final double other = push.applyAsDouble(middle + leaning);
        final double both = (one + other) / 2;
        final double more = (other - one) / 2 * inward;
        return new Pushed(both - more, both + more);
    }
}
