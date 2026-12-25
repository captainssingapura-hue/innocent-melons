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
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * The woods of a land in winter, its broadleaved trees bare and its conifers pines with their needles. They are met as
 * the land's own trees are, and nothing is added to the scene for them; what else the land grows is drawn by the land's
 * own place.
 *
 * @param land    the land
 * @param base    how high over the sea its base level is, in metres
 * @param counted how many times ground has been cleared of its trees so far, by whoever clears any: the woods are
 *                made again of the trees left whenever it is another
 */
public record Winter(Relief land, double base, LongSupplier counted) implements Besides {

    /** Woods nobody clears. */
    public Winter(final Relief land, final double base) {
        this(land, base, () -> 0);
    }

    /** It, where a run asks for it: {@code -Dland.growth.woods=winter}. */
    public record Asked(Relief land, double base) {

        public List<Besides> besides() {
            return besides(() -> 0);
        }

        /** The same, its ground cleared by whoever counts so. */
        public List<Besides> besides(final LongSupplier counted) {
            return "winter".equals(System.getProperty("land.growth.woods")) ? List.of(new Winter(land, base,
                    counted)) : List.of();
        }
    }

    @Override
    public Changes into(final Changes changes) {
        return changes;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        return new WinterDrawn(card, laid, around, land, new WinterTrees(land, base), new Wanted(), counted);
    }
}
