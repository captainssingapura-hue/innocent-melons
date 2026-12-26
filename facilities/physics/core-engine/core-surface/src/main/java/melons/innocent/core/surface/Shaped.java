package melons.innocent.core.surface;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.ShapeImpl;
import melons.innocent.physics.existences.Surfaces;

import java.util.Optional;

/**
 * Any thing as a provider: the surface it offers is what its own shape says is under the spot, and nothing is
 * known here of what shape that is. A box answers with its faces that are turned upward, a round thing with its
 * own outside, and whatever shape comes next answers for itself. What is added here is what is not the shape's to
 * say: what the surface is made of and what state it is in, and whether a mover meets that spot of it as level
 * or as a slope. That it curves is told by asking again a little further on.
 *
 * @param name  what the thing is called
 * @param shape its shape
 * @param facts what its surface is made of and what state it is in
 */
public record Shaped(String name, ShapeImpl<?> shape, Facts facts) implements Provider {

    /** How far from square to down it may face and count as level, in degrees. */
    private static final double LEVEL = 0.5;

    @Override
    public Optional<Patch> under(final Spot spot, final Spot down, final double reach) {
        return shape.under(spot, down, reach).map(top -> {
            final double steep = Math.toDegrees(Math.acos(Math.min(1, -top.faces().dot(down))));
            return new Patch(name, top.at(), top.faces(), down,
                    steep < LEVEL ? new Surfaces.Level() : new Surfaces.Slope(), facts.material(name, top.at()),
                    facts.condition(name, top.at()), top.within(), top.below());
        });
    }
}
