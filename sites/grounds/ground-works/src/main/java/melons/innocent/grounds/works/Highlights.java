package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;

import java.util.List;
import java.util.function.Supplier;

/**
 * Areas marked on a base's land, picked out where it is drawn. They are aids to whoever looks, no part of the land:
 * nothing is put into the scene for them, nobody is stopped by them, and they are laid over the finished picture.
 *
 * @param land  the land
 * @param areas the areas
 */
public record Highlights(Relief land, List<Highlighted> areas) implements Besides {

    public Highlights {
        areas = List.copyOf(areas);
    }

    @Override
    public Changes into(final Changes changes) {
        return changes;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        return new HighlightsDrawn(card, laid, around, land, areas);
    }
}
