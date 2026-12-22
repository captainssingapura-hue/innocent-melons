package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * How a land's picture goes on finer than its tiles near the eye, where the land is made finer than its points: a tile
 * opens into four tiles half its size each way, and those again, as deep as the land is made fine or as the window's
 * list says, each where the eye, or where it will soon be, is within so many of its widths, counted over the ground
 * and up; so from high up nothing under the eye opens finer than it needs. What it opened into is let go once the eye
 * is twice as far.
 */
final class Finer {

    /** A block finer than a tile opens where the eye is within so many of its widths, over the ground and up. */
    private static final double WIDTHS = 1.5;
    /** What a block opened into is let go where the eye is so many times further than it opens at. */
    private static final double GONE = 2;

    private final Relief relief;
    private final Optional<Dial> dial;

    /** For {@code relief}, its list in the window saying how many of its halvings are drawn, unless it has none. */
    Finer(final Relief relief) {
        this.relief = relief;
        final int most = relief.fine();
        final List<String> steps = new ArrayList<>();
        for (int halvings = 0; halvings <= most; halvings++) {
            steps.add(halvings == 0 ? "none: its own points" : String.format("%d, points %.2f m apart", halvings,
                    relief.apart() / (1 << halvings) / 100));
        }
        final int first = Math.clamp(Integer.getInteger("land.fine.drawn", most), 0, most);
        this.dial = most > 0 ? Optional.of(new Dial("The land drawn finer than its points near the eye", steps,
                first)) : Optional.empty();
    }

    /** Its list in the window, where the land is made finer at all. */
    Optional<Dial> dial() {
        return dial;
    }

    /** How many halvings finer than a tile are drawn now. */
    int deep() {
        return dial.map(Dial::step).orElse(0);
    }

    /**
     * Whether a block of a tile or finer opens, the eye at {@code eye} and soon at {@code soon}: reckoning how far
     * it is, and making the four it opens into where it has none yet. They are drawn only once all four are ready.
     */
    boolean opens(final Block block, final Spot eye, final Spot soon) {
        if (block.times() > 1) {
            return false;
        }
        block.seenAbove(eye, soon, relief::natural);
        if (block.finer() >= deep() || block.away() >= WIDTHS * block.size()) {
            return false;
        }
        if (block.children().isEmpty()) {
            final double half = block.size() / 2;
            for (int child = 0; child < 4; child++) {
                block.children().add(new Block(1, block.finer() + 1, block.across() + child % 2 * half,
                        block.along() + child / 2 * half, half));
            }
        }
        return true;
    }

    /** Reckons how far a block finer than a tile is, before it is wanted on the card. */
    void seen(final Block block, final Spot eye, final Spot soon) {
        block.seenAbove(eye, soon, relief::natural);
    }

    /**
     * Lets go of what a block drawn itself opened into, once the eye is far enough that it will not soon open again
     * and none of it is being worked out: {@code closed} is told of each block let go.
     */
    void released(final Block block, final Consumer<Block> closed) {
        if (block.times() == 1 && !block.children().isEmpty() && block.away() > GONE * WIDTHS * block.size()
                && !block.busy()) {
            block.unopened(closed);
        }
    }
}
