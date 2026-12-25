package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.List;

/**
 * Which tree stands where a land has one: at the same foot, turned and sized as that is. A conifer is a Chinese pine,
 * with its needles; a broadleaved tree is bare. A pale one
 * is
 * a white birch; of the others most are oaks, and low down, where farms are, more than a third walnuts, the fewer the
 * higher. The shares are chosen. Two trees are grown of each kind, and which of them stands is by how it is turned.
 *
 * @param land the land
 * @param base how high over the sea its base level is, in metres
 */
record WinterTrees(Relief land, double base) {

    private static final List<Kind> KINDS = List.of(Kind.OAK, Kind.WALNUT, Kind.BIRCH, Kind.PINE);
    private static final int EACH = 2;
    /** Between which heights over the sea walnuts go from their share of the broad ones to none. */
    private static final double LOW = 1_100;
    private static final double HIGH = 1_700;
    private static final double WALNUTS = 0.4;
    /** At how many places round a trunk's foot the land is asked its height, and how far out for the trunk's own. */
    private static final int ROUND = 8;
    private static final double SPREAD = 1.15;

    /** The trees as grown: two of each kind, one kind after another. */
    List<WoodDrawn.Grown> grown() {
        final List<WoodDrawn.Grown> grown = new ArrayList<>();
        for (final Kind kind : KINDS) {
            for (int number = 1; number <= EACH; number++) {
                grown.add(new WoodDrawn.Grown(kind, kind.tree(number)));
            }
        }
        return grown;
    }

    /** All that stand on the land. */
    List<WoodDrawn.Planted> planted() {
        return land.heights().map(heights -> heights.grown(land::high)).orElse(List.of()).stream().filter(tree ->
                tree.sort().tree()).map(this::planted).toList();
    }

    private WoodDrawn.Planted planted(final Grown tree) {
        final double chance = tree.turned() * 7.31 % 1;
        final double walnuts = WALNUTS * Math.clamp((HIGH - base - tree.foot().up() / 100) / (HIGH - LOW), 0, 1);
        final int kind = switch (tree.sort()) {
            case CONIFER -> 3;
            case PALE_BROADLEAF -> 2;
            default -> chance < walnuts ? 1 : 0;
        };
        return new WoodDrawn.Planted(kind * EACH + (int) (tree.turned() * 3.7 % EACH), new Mat4(new
                Vec3(tree.foot().across(),
                rooted(tree, KINDS.get(kind)), tree.foot().along())).times(new Turned(new Vec3(0, 1, 0),
                        tree.turned()).matrix()).times(
                        new Sized(tree.sized()).matrix()), tree.sized());
    }

    /**
     * How high a tree's foot is set: no higher than the land is anywhere round the foot of its trunk, so that on a
     * slope the trunk goes into the ground all round and no part of its foot hangs over the downhill side.
     */
    double rooted(final Grown tree, final Kind kind) {
        final double out = kind.habit().trunkThick() * kind.habit().flare() * tree.sized() * SPREAD;
        double lowest = tree.foot().up();
        for (int step = 0; step < ROUND; step++) {
            final double angle = 2 * Math.PI * step / ROUND;
            lowest = Math.min(lowest, land.high(tree.foot().across() + out * Math.cos(angle),
                    tree.foot().along() + out * Math.sin(angle)));
        }
        return lowest;
    }

    /** How many of {@code planted} are each of the grown, of one. */
    List<Double> shares(final List<WoodDrawn.Planted> planted) {
        final double[] many = new double[KINDS.size() * EACH];
        planted.forEach(tree -> many[tree.grown()] += 1.0 / planted.size());
        return java.util.Arrays.stream(many).boxed().toList();
    }
}
