package melons.innocent.core.subworld;

import melons.innocent.core.index.Mesh;

/**
 * Room by a sub-world's own pieces: a box is clear where it reaches into none of them. An opening is where no piece
 * is, so whatever fits an opening goes through it. The pieces are put into a small index of the sub-world's own,
 * made once as the room is, so a box is answered from the few pieces near it.
 *
 * @param mesh the levels of the sub-world's own index
 */
public record ByParts(Mesh mesh) implements Feeding<Room> {

    /** A kilometre at the top and steps of ten down to ten centimetres. */
    public ByParts() {
        this(new Mesh(100_000, 4, 10));
    }

    @Override
    public Room fed(final Inner world) {
        return new Pieces(world.parts(), mesh)::clear;
    }
}
