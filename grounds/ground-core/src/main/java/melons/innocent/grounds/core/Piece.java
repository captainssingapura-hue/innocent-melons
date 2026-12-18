package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * One piece of what a piece of ground is said by: a full shape in three dimensions, and what it is of throughout. Its
 * shape is a box square to the ground's own frame; or, where it is topped, as much of that box as is under a surface.
 */
public record Piece(Bounds shape, Ground of, List<Surface> top) implements Scalar {

    public Piece {
        top = List.copyOf(top);
    }

    /** A box, all of it. */
    public Piece(final Bounds shape, final Ground of) {
        this(shape, of, List.of());
    }

    /** As much of {@code shape} as is under {@code top}. */
    public Piece(final Bounds shape, final Ground of, final Surface top) {
        this(shape, of, List.of(top));
    }
}
