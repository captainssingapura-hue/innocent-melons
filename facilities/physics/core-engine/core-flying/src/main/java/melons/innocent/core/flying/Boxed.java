package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.collision.Body;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.free.Feelers;
import melons.innocent.core.free.Spread;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;

/**
 * A load that is a box, its weight all through it.
 *
 * @param mass how heavy it is, in kilograms
 * @param size how large it is, across, up and along, in metres
 */
public record Boxed(double mass, Spot size) {

    private static final double CM = 100;
    /** How much of the largest side it shows the air counts as its drag area: it turns about as it hangs. */
    private static final double BLUNT = 0.9;
    /** How far over it, for how long it is, its slings come together. */
    private static final double SLINGS = 0.6;
    private static final double LEAST = 1;

    /** It as the engine goes by it. */
    public Load load() {
        final Spot half = size.times(0.5);
        final Block all = new Block(Block.Sort.LOAD, "load", half.times(-1), half);
        final Bounds box = new Bounds(half.times(-CM), half.times(CM));
        return new Load(mass, new Spread(mass, List.of(), 1).turning(size, new Spot(0, 0, 0)), new Bulk(new Body(List
                .of(box)), new Feelers(List.of(all), new Spot(0, 0, 0)).spots()), BLUNT * size.up() * Math.max(size
                        .across(), size.along()), half.up() + Math.max(LEAST, SLINGS * Math.max(size.across(), size
                                .along())), half.up());
    }
}
