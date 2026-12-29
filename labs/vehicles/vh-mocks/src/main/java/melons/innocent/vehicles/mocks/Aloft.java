package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Rotary;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** The sheet of what rolls on three small wheels till it flies, in metres, kilograms, newtons and radians. */
record Aloft() {

    /**
     * A light open gyroplane: whoever flies it and one behind, one after the other in the open, the rotor on a mast at
     * their backs, the engine behind that pushing, and the tail on a tube under the propeller.
     */
    Sheet gyroplane() {
        final Tyre tyre = new Tyre(0.2, 0.12);
        return new Sheet(new Weight(480, 1.05, 580, 1.05), new Carried.OnWheels(List.of(
                new Axle(0, List.of(0.0), tyre, false, false, Math.toRadians(30), new Springs(Springs.Hung.APART,
                        14_000, 0, 0.1, 0.06).on(new Dampers(0.5, 0.8))),
                new Axle(1.6, 1.9, tyre, new Springs(Springs.Hung.APART, 26_000, 0, 0.16, 0.08).on(new Dampers(0.5,
                        0.8)))), 0.14, new Handling(0.8, 0.1, 0, 4, 0.5, 2, 5, 0.15), false).flying(new Rotary(4.2,
                                0.44, 0.06, 200, new Spot(0, 2.62, -1.6), Math.toRadians(9), 23, new Spot(0, 1.25,
                                        -2.56), new Spot(0, 0.95, -3.6), 0.75, 0.6, 26)), Optional.of(new Power(84_000,
                                                5.8, 0.75, 0.015)), List.of(
                        new Block(Block.Sort.BODY, "pod", 0.72, 0.24, 0.86, -1.46, 0.62),
                        new Block(Block.Sort.RIDER, "rider", 0.6, 0.86, 1.78, -0.72, -0.12),
                        new Block(Block.Sort.BODY, "second seat", 0.44, 0.86, 1.6, -1.42, -0.8),
                        new Block(Block.Sort.UNDER, "mast", 0.14, 0.24, 2.5, -1.7, -1.54),
                        new Block(Block.Sort.UNDER, "engine", 0.78, 0.94, 1.56, -2.5, -1.72),
                        new Block(Block.Sort.UNDER, "boom", 0.1, 0.24, 0.36, -3.95, -1.72),
                        new Block(Block.Sort.WING, "tail", 1.7, 0.4, 1.62, -3.95, -3.2)));
    }
}
