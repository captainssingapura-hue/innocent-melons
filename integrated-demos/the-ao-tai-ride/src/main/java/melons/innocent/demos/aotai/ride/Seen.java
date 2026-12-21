package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.rider.RiderDrawn;

import java.util.Set;

/**
 * The GLM motorcycle on the card, drawn as its bench draws it, carried where the ride has it ({@link Placing}); and
 * its rider on it, if one is aboard ({@link Aboard}), carried with it and its hands going with the bars, both drawn as
 * the rider's own module draws them ({@link RiderDrawn}). Seen from the rider's own eyes, the rider is drawn without
 * its head and neck, and so without what it wears on its head.
 *
 * @param placing where the motorcycle is drawn
 * @param drawn   it and its rider on the card
 */
record Seen(Placing placing, RiderDrawn drawn) implements AutoCloseable {

    /** It put on {@code card}, nobody on it yet. */
    Seen(final Glm bike, final Card card, final Laid laid) {
        this(new Placing(bike), new RiderDrawn(card, laid, bike.built()));
    }

    /** Its rider put on the card once made, and covered as now asked: before a frame, never within one. */
    void readied(final Aboard aboard) {
        aboard.readied(drawn);
    }

    /**
     * What of it and its rider is solid, by {@code pass} as {@code camera} sees them, as {@code it} has it; the
     * rider's head left out where {@code headless}.
     */
    void drawn(final Pass pass, final Camera camera, final Shown it, final Aboard aboard, final boolean headless) {
        drawn.drawn(pass, camera, aboard.ride(placing.carried(it), part -> placing.moved(part, it), it.bars()),
                headless ? Set.of(Part.HEAD, Part.NECK) : Set.of());
    }

    @Override
    public void close() {
        drawn.close();
    }
}
