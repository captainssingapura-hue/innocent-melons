package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;

import java.util.List;

/**
 * One column of a land's tiles as one solid, from the bottom of the lowest layer the land has up to its surface: the
 * ground under the surface throughout, with whatever is dug over the column cut from it. It is the same surface as the
 * column's tiles have, at the same points, so the same triangles; but one solid where they are a tile to each layer,
 * so nothing of it has a bottom or a top but the land's own.
 *
 * @param relief the land, as finely as the column is to be had
 * @param column which column, counted across from the map's least edge
 * @param row    which row, counted along
 */
public record Column(Relief relief, int column, int row) {

    /** Its least corner, at the bottom of the lowest layer: where its own frame stands. */
    public Spot corner() {
        return new Stack(relief).corner(new TileAt(column, row, new Stack(relief).lowest()));
    }

    /** Its surface in its own frame, with whatever is dug over it. */
    public Surface surface() {
        final Spot corner = corner();
        final double size = relief.tile();
        final Bounds over = new Bounds(new Spot(0, 0, 0), new Spot(size, 0, size));
        final Bounds there = new Bounds(corner, corner.plus(new Spot(size, 0, size)));
        return new Lined(over, relief.apart(), (x, z) -> relief.natural(corner.across() + x, corner.along() + z)
                - corner.up()).surface().with(relief.pads().stream().filter(pad -> pad.over(there)).map(pad -> pad
                .from(corner)).toList());
    }

    /** Its shape in its own frame: all of it under its surface, one solid. */
    public Massed shape() {
        final Surface top = surface();
        final double size = relief.tile();
        final Bounds box = new Bounds(new Spot(0, 0, 0), new Spot(size, top.reach(new Bounds(new Spot(0, 0, 0),
                new Spot(size, 0, size))).most().up(), size));
        return new Heap(List.of(new Heaped(box, top)), List.of());
    }
}
