package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a tree that drops its leaves is like when it is not in full leaf. Its trunk is the same all year.
 *
 * @param by      when it opens them and drops them
 * @param opening its leaves as they come out
 * @param turned  its leaves before they fall
 * @param bare    its crown with none
 */
record Shedding(Leafing by, Vec3 opening, Vec3 turned, Crown bare) {

    /** {@code tree}, which is in full leaf, with its leaves as {@code leaf} has them. */
    PlantSheet.Standing dressed(final PlantSheet.Standing tree, final InLeaf leaf) {
        return switch (leaf) {
            case OPENING -> tree.crowned(tree.crown().tinted(opening));
            case FULL -> tree;
            case TURNING -> tree.crowned(tree.crown().tinted(turned));
            case BARE -> tree.crowned(bare);
        };
    }
}
