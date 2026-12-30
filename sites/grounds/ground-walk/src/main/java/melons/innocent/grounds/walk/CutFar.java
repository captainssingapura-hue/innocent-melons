package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Relief;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * A land as it is cut far off: by what is dug in it told no more finely than is seen from there, asked of whoever digs
 * it the first time far land is drawn. A road is thousands of cuts near by, and a block of land that is kilometres
 * wide would be parted by every one of them.
 */
final class CutFar {

    /**
     * How far what is dug may be off itself, in centimetres: ground whose points are so far apart as to be far off is
     * seen from some kilometres and more, where one point of a picture is a metre or two.
     */
    private static final double OFF = 25;

    private final DoubleFunction<List<Dug>> told;
    private Optional<List<Dug>> dug = Optional.empty();

    /** {@code told} says what is dug, so many centimetres off itself at most. */
    CutFar(final DoubleFunction<List<Dug>> told) {
        this.told = told;
    }

    /** {@code land} cut so. */
    synchronized Relief of(final Relief land) {
        if (dug.isEmpty()) {
            // as the land has them, found by where they are: for all that ask later
            dug = Optional.of(land.dug(told.apply(OFF)).pads());
        }
        return land.dug(dug.get());
    }
}
