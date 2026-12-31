package melons.innocent.core.free;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.touch.Hold;

/**
 * What is round a vehicle for a tick, as a value: the core gathers it, and hands it to the engine with the vehicle. It
 * says nothing of any ground's height, only what is near a spot, so a bridge over a road, a bank and a wall are all
 * one to whoever asks. In metres, in the world's frame.
 */
public interface Round {

    /** The surfaces within {@code reach} of {@code spot}, one at most of each solid; none that is buried in another. */
    List<Near> near(Spot spot, double reach);

    /**
     * The nearest of them that {@code is} what is asked for, the first said of two as near; quicker to ask than all.
     */
    default Optional<Near> nearest(final Spot spot, final double reach, final Predicate<Near> is) {
        return near(spot, reach).stream().filter(is).min(Comparator.comparingDouble(Near::far));
    }

    /** The same as far as {@code reach} goes round {@code spot}, for whoever asks much of there: quicker to ask. */
    Round about(Spot spot, double reach);

    /**
     * Where {@code bulk}, which is the bodywork of something, comes to anything, going {@code from} how it stands
     * {@code to} how it would stand, and turning on the way as it does: nowhere, and it may go so.
     */
    List<Met> met(Bulk bulk, Moves from, Moves to);

    /** How a tyre holds at {@code spot} of a surface. */
    Hold tyre(Spot spot);
}
