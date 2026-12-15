package melons.innocent.testkit.playground;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.function.Function;

/**
 * One way to walk over something, straight along: what is to be walked over, where a figure starts and faces, where
 * it has got over it, and how that should come out by the figure's own measures.
 *
 * @param name      what it is called, its station's name first
 * @param pieces    what stands there; none, for a lane walked the other way over another's pieces
 * @param start     where the figure's feet are set down
 * @param finish    where it has got over it, as far along the lane as matters
 * @param expecting how it should come out, for a figure of some measures
 */
public record Lane(String name, List<Piece> pieces, Spot start, Spot finish, Function<Measures, Outcome> expecting) {

    public Lane {
        pieces = List.copyOf(pieces);
    }

    /** Which way a figure starts facing, in degrees. */
    public double yaw() {
        return finish.along() > start.along() ? 0 : 180;
    }

    /** Whether {@code feet} have got as far along as its finish. */
    public boolean over(final Spot feet) {
        return finish.along() > start.along() ? feet.along() >= finish.along() : feet.along() <= finish.along();
    }

    /** How far it is from its start to its finish, in centimetres along. */
    public double far() {
        return Math.abs(finish.along() - start.along());
    }

    /** The same pieces walked the other way, from its finish to its start, which is another lane. */
    public Lane back(final String called, final Function<Measures, Outcome> expected) {
        return new Lane(called, List.of(), finish, start, expected);
    }

    /** How it should come out for a figure {@code size} of full size. */
    public Outcome expected(final double size) {
        return expecting.apply(new Measures(size));
    }
}
