package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * A tile's ground, from the relief it is a tile of and where in the stack it is: its surface, the relief's over its
 * footprint, in its own frame, whose corner is the tile's least corner at its bottom; or itself said piecewise, a box
 * of rock, all of it where the surface is over its top throughout and else as much of it as is under the surface.
 */
public record TileGroundOf(Attribute relief, Attribute at, boolean piecewise) implements Derivation {

    @Override
    public String name() {
        return piecewise ? "the pieces of a tile" : "the surface of a tile";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(relief, at)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Relief land = (Relief) given.get(0);
        final Spot corner = new Stack(land).corner((TileAt) given.get(1));
        final double size = land.tile();
        final Bounds over = new Bounds(new Spot(0, 0, 0), new Spot(size, 0, size));
        // the ground as nature left it, and whatever is dug in this tile: of what is dug elsewhere it knows nothing
        final Bounds there = new Bounds(corner, corner.plus(new Spot(size, 0, size)));
        final Surface surface = new Lined(over, land.apart(),
                (x, z) -> land.natural(corner.across() + x, corner.along() + z) - corner.up()).surface().with(land
                        .pads().stream().filter(pad -> pad.over(there)).map(pad -> pad.from(corner)).toList());
        if (!piecewise) {
            return surface;
        }
        final Bounds box = new Bounds(new Spot(0, 0, 0), new Spot(size, size, size));
        final boolean full = surface.reach(over).least().up() >= size;
        final Ground rock = land.ofItsRock(Ground.ROCK);
        return new Pieces(box, List.of(full ? new Piece(box, rock) : new Piece(box, rock, surface)));
    }
}
