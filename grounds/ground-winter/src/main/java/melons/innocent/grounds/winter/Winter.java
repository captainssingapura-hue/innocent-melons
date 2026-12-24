package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Besides;

import java.util.List;
import java.util.function.Supplier;

/**
 * The woods of a land in winter, its broadleaved trees bare and its conifers pines with their needles. They are met as
 * the land's own trees are, and nothing is added to the scene for them; what else the land grows is drawn by the land's
 * own place.
 *
 * @param land the land
 * @param base how high over the sea its base level is, in metres
 */
public record Winter(Relief land, double base) implements Besides {

    /** It, where a run asks for it: {@code -Dland.growth.woods=winter}. */
    public record Asked(Relief land, double base) {

        public List<Besides> besides() {
            return "winter".equals(System.getProperty("land.growth.woods")) ? List.of(new Winter(land, base)) :
                    List.of();
        }
    }

    @Override
    public Changes into(final Changes changes) {
        return changes;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        return new WinterDrawn(card, laid, around, land, new WinterTrees(land, base), new Wanted());
    }
}
