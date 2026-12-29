package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The vehicles of a drive on the card, each put there when it is first driven and kept there, so that one gone back to
 * is there at once. All on the card's thread.
 */
final class OnCard implements AutoCloseable {

    private final Map<Driveable, RoughSeen> seen = new IdentityHashMap<>();
    private final Card card;
    private final Laid laid;

    OnCard(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
    }

    /** {@code car} put there, if it is not there yet: never while a picture is drawn. */
    void ready(final Driveable car) {
        if (!seen.containsKey(car)) {
            seen.put(car, new RoughSeen(car, card, laid));
        }
    }

    /** {@code car} drawn by {@code pass} as {@code camera} sees it, from its driver's seat or not. */
    void drawn(final Driveable car, final Pass pass, final Camera camera, final RoughShown it, final boolean seated) {
        Optional.ofNullable(seen.get(car)).ifPresent(one -> one.drawn(pass, camera, it, seated));
    }

    @Override
    public void close() {
        seen.values().forEach(RoughSeen::close);
        seen.clear();
    }
}
