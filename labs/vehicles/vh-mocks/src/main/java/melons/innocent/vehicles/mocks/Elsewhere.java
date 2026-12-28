package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** The usual sheets of what goes on water and in the air, in metres, kilograms, newtons and radians. */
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

    /** One with a rotor at either end of its wing, standing up; its nought under those. */
    Sheet tiltRotor() {
        final Spot left = new Spot(-7.8, 4.05, -1);
        return new Sheet(new Weight(15_500, 2.2, 23_900, 2.1), new Carried.ByRotors(5.8, 14.2, 0, 6.6,
                Math.toRadians(97.5)), Optional.of(new Power(9_000_000, 5, 5, 0.02)), List.of(
                        new Block(Block.Sort.BODY, "fuselage", 2.5, 0.75, 3.3, -6.9, 5.4),
                        new Block(Block.Sort.CABIN, "cockpit", 2, 1, 2.7, 5.4, 7),
                        new Block(Block.Sort.BODY, "tail", 1.5, 2.2, 3.5, -10.2, -6.9),
                        new Block(Block.Sort.WING, "tailplane", 5.6, 3.5, 3.7, -10.3, -8.9),
                        new Block(Block.Sort.WING, "left fin", new Spot(-2.9, 2.95, -10.3), new Spot(-2.7, 5.2,
                                -8.6)),
                        new Block(Block.Sort.WING, "right fin", new Spot(2.7, 2.95, -10.3), new Spot(2.9, 5.2, -8.6)),
                        new Block(Block.Sort.WING, "wing", 13, 3.6, 4.05, -1.2, 1.2),
                        new Block(Block.Sort.UNDER, "left nacelle", left.plus(new Spot(0, -1.7, 0)),
                                left.plus(new Spot(1.4, 1.9, 2))),
                        new Block(Block.Sort.UNDER, "right nacelle", new Spot(6.4, 2.35, -1), new Spot(7.8, 5.95, 1)),
                        new Block(Block.Sort.UNDER, "nose wheel", 0.5, 0, 0.75, 4.2, 4.9),
                        new Block(Block.Sort.UNDER, "main wheels", 3.2, 0, 0.9, -2.7, -1.8)));
    }
}
