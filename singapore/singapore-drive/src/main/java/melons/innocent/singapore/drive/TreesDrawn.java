package melons.innocent.singapore.drive;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.WoodDrawn;
import melons.innocent.road.tiles.Stood;

import java.util.ArrayList;
import java.util.List;

/**
 * The trees along the roads on the card, as the plants lab grows and draws them: a few of each kind, each standing in
 * many places, turned another way in each. Closed, they are gone from the card.
 */
final class TreesDrawn implements AutoCloseable {

    /** How many different trees of a kind there are, and how many ways round one may stand. */
    private static final int EACH = 4;
    private static final int WAYS = 64;

    private final List<Kind> kinds;
    private final WoodDrawn wood;
    private int standing;

    /** None standing yet, of {@code kinds}. */
    TreesDrawn(final Card card, final Laid laid, final List<Kind> kinds) {
        this.kinds = List.copyOf(kinds);
        final List<WoodDrawn.Grown> grown = new ArrayList<>();
        for (final Kind kind : kinds) {
            for (int number = 1; number <= EACH; number++) {
                grown.add(new WoodDrawn.Grown(kind, kind.tree(number)));
            }
        }
        this.wood = new WoodDrawn(card, laid, grown, List.of());
        wood.capped(Stage.LIMBS);
    }

    /** Those that stand from now on. */
    void standing(final List<Stood> trees) {
        standing = trees.size();
        wood.replanted(trees.stream().map(this::planted).toList());
    }

    private WoodDrawn.Planted planted(final Stood tree) {
        final double turned = 2 * Math.PI * (tree.number() / EACH % WAYS) / WAYS;
        final Mat4 round = new Mat4(new Vec3(Math.cos(turned), 0, -Math.sin(turned)), new Vec3(0, 1, 0),
                new Vec3(Math.sin(turned), 0, Math.cos(turned)));
        return new WoodDrawn.Planted(kinds.indexOf(new Grown(tree.name()).kind()) * EACH + tree.number() % EACH,
                new Mat4(new Vec3(tree.x(), tree.up(), tree.z())).times(round), 1);
    }

    void drawn(final Pass pass, final Camera camera) {
        if (standing > 0) {
            wood.drawn(pass, camera);
        }
    }

    /** How many stand. */
    int standing() {
        return standing;
    }

    @Override
    public void close() {
        wood.close();
    }
}
