package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * Room by a sub-world's plain blocks, what any pair falls back on: a box is clear where it reaches into none of the
 * blocks the sub-world has at a fineness. Nothing of the sub-world's inside is read, so nothing gets into it; rough
 * to that fineness.
 *
 * @param size how big the blocks' cells are, in centimetres
 */
public record ByBlocks(double size) implements Feeding<Room> {

    @Override
    public Room fed(final Inner world) {
        final List<Bounds> blocks = world.blocks(size);
        return box -> blocks.stream().noneMatch(box::overlaps);
    }
}
