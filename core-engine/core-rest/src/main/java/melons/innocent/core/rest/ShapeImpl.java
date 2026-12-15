package melons.innocent.core.rest;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A shape as the core engine reckons with it, of one kind of shape that physics knows: a leaf of the shapes' tree
 * (the physics aggregator's {@code Shapes}). The kind is in its type, so what is true of the kind across that tree,
 * that it rests on a face, tips, rolls or never moves, can be asked of any shape the engine has; and which kinds
 * the engine reckons with is told by which have a shape here: a box, an ellipsoid and a slab that never moves.
 *
 * @param <K> the kind of shape it is
 */
public interface ShapeImpl<K extends Leaf<?>> {

    /** The kind of shape it is. */
    K kind();

    /** How much room it takes, in cubic metres. */
    double room();

    /** How far the furthest of it is from its middle, in centimetres. */
    double reaches();

    /**
     * How hard a thing of this shape weighing so many {@code kilograms} is to set turning about a line through its
     * middle, the line {@code along} lying as said in the shape's own frame and one long: in kilograms times
     * centimetres squared.
     */
    double turnsHard(Spot along, double kilograms);

    /**
     * Whether {@code spot}, in the shape's own frame, is within it: how far in, and which way is out. Nothing,
     * where it is not. This is the whole of what anything that meets a thing needs of its shape.
     */
    Optional<Within> within(Spot spot);

    /**
     * Its surface under {@code spot}: the first of its outside met going {@code down} from there, one long, no
     * further than {@code reach}; all in its own frame. Nothing, where it has no surface there. A surface is
     * always its thing's own shape, and only what moves on the thing asks for it.
     */
    Optional<Topped> under(Spot spot, Spot down, double reach);

    /**
     * Whether anything within {@code within} of {@code spot}, a spot in its own frame, could be in it: asked
     * first and cheaply, before anything finer, so it may say yes of what turns out not to touch it and must
     * never say no of what does. Unless a shape knows better, it goes by how far the shape reaches from where
     * its frame begins.
     */
    default boolean near(final Spot spot, final double within) {
        return spot.length() <= reaches() + within;
    }
}
