package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.works.Within;

import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * A place that knows what it holds of the card, though others hold some of it too: whatever the card's memory goes up
 * or down by while this is made and each time it is readied, which is all that puts anything of it there.
 */
public final class Weighed extends Within {

    private final Card card;
    private double megabytes;

    /** What {@code making} makes on {@code card}. */
    public Weighed(final Card card, final Supplier<Place> making) {
        final double before = card.memory().carded();
        super(making.get());
        this.card = card;
        this.megabytes = card.memory().carded() - before;
    }

    /** How many megabytes of the card's own memory it holds. */
    public double megabytes() {
        return megabytes;
    }

    @Override
    public void begun(final Camera camera) {
        weighed(() -> super.begun(camera));
    }

    @Override
    public void loaded(final Camera camera) {
        weighed(() -> super.loaded(camera));
    }

    private void weighed(final Runnable putting) {
        final double before = card.memory().carded();
        putting.run();
        megabytes += card.memory().carded() - before;
    }

    /** What it says of whatever in it is baked: how it is drawn, and what its bakes cost to make and take to keep. */
    public String baked() {
        return said().lines().filter(line -> line.contains("baked")).collect(Collectors.joining("\n"));
    }
}
