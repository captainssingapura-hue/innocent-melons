package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The trees near the eye of a land whose woods are known, every one a copy of its sort where it stands: the trees of
 * one block of the land at a time, worked out on another thread as the block is, and let go with it.
 */
final class Stands implements AutoCloseable {

    private static final double METRE = 100;

    /** The trees of a block on the card, by what they look like, and where the block's middle is. */
    record Stand(Map<Guise, Copies> trees, double across, double along) implements AutoCloseable {

        /** How many trees they are. */
        int count() {
            return trees.values().stream().mapToInt(Copies::count).sum();
        }

        @Override
        public void close() {
            trees.values().forEach(Copies::close);
        }
    }

    private final Card card;
    private final Laid laid;
    private final Looks looks;
    private final TreesFormed formed = new TreesFormed();
    private final double shadows = new Reach().shadows() * METRE;
    private final Map<Guise, Whole> wholes = new LinkedHashMap<>();

    Stands(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
        this.looks = new Looks(card, laid);
    }

    /**
     * Has every sort of tree in all its looks on the card beforehand, so that nothing waits for it once the first are
     * to be drawn.
     */
    void readied() {
        Stream.of(Growing.values()).filter(Growing::tree).flatMap(sort -> sort.guises().stream()).forEach(
                tree -> wholes.computeIfAbsent(tree, this::whole));
    }

    /**
     * Where every tree of a block of the picture stands, by what it looks like: as each block of the ground there says
     * of its own. No card is asked.
     */
    Map<Guise, List<Mat4>> standing(final GroundBlocks ground, final Block block) {
        final double half = block.size() / 2;
        final Map<Guise, List<Mat4>> trees = new LinkedHashMap<>();
        final Bounds square = new Bounds(new Spot(block.across(), 0, block.along()), new Spot(block.across() + block
                .size(), 0, block.along() + block.size()));
        ground.about(square).stream().flatMap(one -> one.standing(block.across() + half, block.along() + half, half)
                .stream()).filter(tree -> in(block, tree.foot())).forEach(tree -> trees.computeIfAbsent(tree.guise(),
                        as -> new ArrayList<>()).add(formed.placed(tree)));
        return trees;
    }

    /** Whether a spot is of a block and not of the next: a tree on the line between two is of one of them. */
    private boolean in(final Block block, final Spot foot) {
        return foot.across() < block.across() + block.size() && foot.along() < block.along() + block.size();
    }

    /** A block's trees put on the card; nothing, where it has none. On the card's thread. */
    Optional<Stand> put(final Map<Guise, List<Mat4>> trees, final Block block) {
        if (trees.isEmpty()) {
            return Optional.empty();
        }
        final Map<Guise, Copies> copies = new LinkedHashMap<>();
        trees.forEach((sort, all) -> {
            wholes.computeIfAbsent(sort, this::whole);
            copies.put(sort, card.copies(laid, all.size()).filled(all.stream().map(laid::copied).toList()));
        });
        return Optional.of(new Stand(copies, block.across() + block.size() / 2, block.along() + block.size() / 2));
    }

    private Whole whole(final Guise tree) {
        return new Whole(card, laid, formed.parts(tree).stream().map(part -> new Whole.Piece(looks.of(new Surfaced().of(
                new Materials.Render())), part.tint(), part.mesh(), new Mat4())).toList());
    }

    /** The trees of {@code stands} drawn, those near by with their shadows. */
    void drawn(final Pass pass, final Camera camera, final List<Stand> stands) {
        final Vec3 eye = camera.eye();
        for (final Stand stand : stands) {
            final boolean near = Math.hypot(eye.x() - stand.across(), eye.z() - stand.along()) <= shadows;
            stand.trees().forEach((sort, copies) -> wholes.get(sort).drawn(pass, camera, copies.standing(near)));
        }
    }

    @Override
    public void close() {
        wholes.values().forEach(Whole::close);
        wholes.clear();
        looks.close();
    }
}
