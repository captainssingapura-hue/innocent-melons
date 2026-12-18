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
 * A garden's ground, from its size and its shaping: its surface, rows of points each as high as its rises and hollows
 * make it there; or itself said piecewise, one piece of soil, all of its box that is under that surface.
 */
public record GardenGroundOf(Attribute size, Attribute shaping, boolean piecewise) implements Derivation {

    @Override
    public String name() {
        return piecewise ? "the pieces of a garden" : "the surface of a garden";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(size, shaping)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final GardenSize garden = (GardenSize) given.get(0);
        final Shaping shaped = (Shaping) given.get(1);
        final double across = garden.width() / 2;
        final double along = garden.length() / 2;
        final Surface surface = new Lined(new Bounds(new Spot(-across, 0, -along), new Spot(across, 0, along)),
                shaped.apart(), (x, z) -> shaped.high(x, z, garden)).surface();
        if (!piecewise) {
            return surface;
        }
        final double top = surface.lattice().highs().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        final Bounds box = new Bounds(new Spot(-across, -shaped.deep(), -along), new Spot(across, Math.max(top, 0),
                along));
        return new Pieces(box, List.of(new Piece(box, Ground.SOIL, surface)));
    }
}
