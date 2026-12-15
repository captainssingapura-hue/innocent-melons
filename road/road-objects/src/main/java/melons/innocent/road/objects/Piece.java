package melons.innocent.road.objects;

import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.ShapeImpl;

/**
 * One piece of a road's structure as an object of the core's world: what it is called, the shape it keeps, and
 * where it stands. It is never moved.
 *
 * @param name   what it is called, as no other piece of its structure is
 * @param shape  its own shape
 * @param placed where its shape's frame is in the world, and how it is turned
 */
public record Piece(String name, ShapeImpl<?> shape, Placed placed) {

    /** How heavy a cubic centimetre of it is counted, in kilograms a cubic metre: concrete's. */
    private static final double DENSE = 2_400;

    /** The piece as a thing of the world, fixed where it stands. */
    public Rigid rigid() {
        return new Rigid(name, shape, DENSE, true);
    }
}
