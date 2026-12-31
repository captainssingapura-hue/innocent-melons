package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** The usual sheets of what goes on water, in metres, kilograms, newtons and radians. */
record Elsewhere() {

    /** A boat for calm water, its cabin on its deck; its nought under its middle, as low as its keel. */
    Sheet boat() {
        return new Sheet(new Weight(9_000, 0.95, 13_000, 1.1), new Carried.Afloat(11.5, 3.2, 0.6,
                Math.toRadians(35)), Optional.of(new Power(75_000, 0.6, 5, 0)), List.of(
                        new Block(Block.Sort.BODY, "hull", 3.2, 0.15, 1.5, -5.9, 4),
                        new Block(Block.Sort.BODY, "bow", 1.8, 0.3, 1.7, 4, 6.1),
                        new Block(Block.Sort.UNDER, "keel", 0.3, 0, 0.15, -5.6, 4),
                        new Block(Block.Sort.CABIN, "cabin", 2.6, 1.5, 3.6, -5.2, 2)));
    }
}
