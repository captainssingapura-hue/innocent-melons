package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grows;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/** The trees of a land as things of a scene: those of its terrain, and those of each groundwork that has any. */
record TreesByName(Stacked land) {

    /** What the trees on a groundwork's ground are called, after its own name. */
    private static final String ITS_TREES = ", its trees";
    /** How far beside its foot any of a tree is met at the most, in centimetres. */
    private static final double BESIDE = 150;

    /** All of them by their names; none, where the land knows none to grow. */
    Map<String, Umbrella> all() {
        final Relief relief = land.relief();
        final GroundBlocks ground = land.ground();
        if (relief.heights().filter(heights -> heights.grows() || heights.woods().isPresent()).isEmpty()) {
            return Map.of();
        }
        final Bounds all = land.umbrella().bounds();
        final Map<String, Umbrella> trees = new ConcurrentSkipListMap<>(Map.of(Stacked.TREES, new TreesInScene(ground
                .terrain(), all)));
        ground.grounds().rounds().entrySet().parallelStream().forEach(work -> {
            final Bounds round = work.getValue();
            final Grows grows = ground.work(work.getKey());
            final Spot size = round.most().minus(round.least());
            final Spot middle = round.middle();
            if (!grows.standing(middle.across(), middle.along(), Math.max(size.across(), size.along()) / 2).isEmpty()) {
                trees.put(work.getKey() + ITS_TREES, new TreesInScene(grows, new Bounds(new Spot(round.least().across()
                        - BESIDE, all.least().up(), round.least().along() - BESIDE), new Spot(round.most().across()
                                + BESIDE, all.most().up(), round.most().along() + BESIDE))));
            }
        });
        return trees;
    }
}
