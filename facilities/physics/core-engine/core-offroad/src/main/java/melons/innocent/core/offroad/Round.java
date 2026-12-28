package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.touch.Hold;

import java.util.List;

/**
 * What is round a vehicle for a tick, as a value: the core gathers it, and hands it to the engine with the vehicle. It
 * says nothing of any ground's height, only what is near a spot, so a bridge over a road, a bank and a wall are all
 * one to whoever asks. In metres, in the world's frame.
 */
public interface Round {

    /** The surfaces within {@code reach} of {@code spot}, one at most of each solid; none that is buried in another. */
    List<Near> near(Spot spot, double reach);

    /** All that may be met in the tick, in pieces: for whoever would know what of a whole vehicle may be near it. */
    Pieces pieces();

    /** How a tyre holds at {@code spot} of a surface. */
    Hold tyre(Spot spot);
}
