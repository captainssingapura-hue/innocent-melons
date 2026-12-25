package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;

import java.util.function.Supplier;

/**
 * What stands on a base's land besides what is composed on it, and is too many to be composed one by one, as a whole
 * village's houses are: it puts itself into the base's scene, and draws itself round the place the base is drawn by.
 * Neither the base nor the land is told what it is.
 */
public interface Besides {

    /** The scene with it in, where {@code changes} has all that is composed. */
    Changes into(Changes changes);

    /**
     * {@code around} with it drawn as well, wherever the scene has it; whatever of it is drawn baked has its pictures
     * among those of {@code gallery}. Closed, it closes {@code around}.
     */
    Place drawn(Card card, Laid laid, Place around, Gallery gallery, Supplier<Scene> scene);

    /**
     * {@code scene} so many {@code seconds} on, as far as it goes of itself: the very same scene unless something of
     * its own has moved. Nothing of most things does.
     */
    default Scene ticked(final Scene scene, final double seconds) {
        return scene;
    }
}
