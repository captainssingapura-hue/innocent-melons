package melons.innocent.plants.leaf;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * The leaves designed so far. Their sizes are usual ones for the kind of tree, from general knowledge and no
 * measured leaf; their shapes are set by eye.
 */
public record Leaves() {

    /** A fig's: large, of five lobes spread as a hand, on a long stalk. */
    public LeafDesign fig() {
        return new LeafDesign(new LeafSheet("a fig leaf", new Foliage.PalmatelyLobed(), 19, 18, 6,
                new Vec3(0.3, 0.52, 0.19)), new Outline.Palmate(5, 104, 0.56, 2.9, 0.58, 0.22),
                new Curl(0.1, 0.1, 0.012, 2.5));
    }

    /** An oak's: of four rounded lobes a side, on next to no stalk. */
    public LeafDesign oak() {
        return new LeafDesign(new LeafSheet("an oak leaf", new Foliage.PinnatelyLobed(), 10, 6, 0.7,
                new Vec3(0.26, 0.47, 0.17)), new Outline.Pinnate(4, 0.5, 0.6, 0.3),
                new Curl(0.16, 0.06, 0.02, 3.5));
    }

    /** All of them. */
    public List<LeafDesign> all() {
        return List.of(fig(), oak());
    }
}
