package melons.innocent.vehicles.mocks;

import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** The sheets of what is small on four wheels, in metres, kilograms, newtons and radians. */
record Smalls() {

    /**
     * A micro van: 3.9 m long and hardly 1.6 m wide, its front wheels each by itself on a strut, its back ones on a
     * beam on leaves, stiff enough for the load it has not got empty.
     */
    Sheet microVan() {
        final Tyre tyre = new Tyre(0.28, 0.155);
        return new Sheet(new Weight(1_050, 0.68, 1_650, 0.84), new Carried.OnWheels(List.of(
                new Axle(0, 1.32, tyre, new Springs(Springs.Hung.APART, 21_000, 5_000, 0.08, 0.08).on(
                        new Dampers(0.3, 0.6))).steered(Math.toRadians(37)),
                new Axle(2.5, 1.3, tyre, new Springs(Springs.Hung.TOGETHER, 30_000, 0, 0.09, 0.08).on(
                        new Dampers(0.25, 0.45, 0.08))).driven(false)), 0.52, new Handling(0.85, 8), false),
                Optional.of(new Power(62_000, 3.5, 1.1, 0.014)), List.of(
                        new Block(Block.Sort.BODY, "body", 1.56, 0.19, 1.0, -3.32, 0.58),
                        new Block(Block.Sort.CABIN, "cabin", 1.46, 1.0, 1.86, -3.3, 0.32)));
    }

    /** A micro truck: the same with a bed behind a cab for two, shorter still. */
    Sheet microTruck() {
        final Tyre tyre = new Tyre(0.265, 0.145);
        return new Sheet(new Weight(830, 0.58, 1_250, 0.74), new Carried.OnWheels(List.of(
                new Axle(0, 1.3, tyre, new Springs(Springs.Hung.APART, 18_000, 3_500, 0.07, 0.07).on(
                        new Dampers(0.3, 0.6))).steered(Math.toRadians(38)),
                new Axle(1.95, 1.28, tyre, new Springs(Springs.Hung.TOGETHER, 28_000, 0, 0.08, 0.07).on(
                        new Dampers(0.25, 0.45, 0.08))).driven(false)), 0.56, new Handling(0.85, 8), false),
                Optional.of(new Power(36_000, 3, 1.15, 0.015).upTo(33)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 0.8, 0.3, 0.6, -2.7, -0.95),
                        new Block(Block.Sort.BODY, "body", 1.47, 0.2, 0.95, -0.95, 0.56),
                        new Block(Block.Sort.CABIN, "cabin", 1.38, 0.95, 1.77, -0.93, 0.36),
                        new Block(Block.Sort.LOAD, "bed", 1.46, 0.6, 0.95, -2.78, -0.99)));
    }

    /**
     * A dune buggy: a tub and a cage of tubes, its engine behind its back wheels, which it drives; light, and every
     * wheel free to go a long way.
     */
    Sheet buggy() {
        return new Sheet(new Weight(780, 0.52, 980, 0.56), new Carried.OnWheels(List.of(
                new Axle(0, 1.55, new Tyre(0.36, 0.2), new Springs(Springs.Hung.APART, 13_000, 2_000, 0.2, 0.16).on(
                        new Dampers(0.35, 0.8))).steered(Math.toRadians(38)),
                new Axle(2.4, 1.55, new Tyre(0.4, 0.3), new Springs(Springs.Hung.APART, 24_000, 0, 0.22, 0.18).on(
                        new Dampers(0.35, 0.8))).driven(true)), 0.38, new Handling(0.95, 9), false),
                Optional.of(new Power(62_000, 6, 0.95, 0.022)), List.of(
                        new Block(Block.Sort.BODY, "tub", 1.1, 0.32, 0.84, -2.15, 0.45),
                        new Block(Block.Sort.CABIN, "cage", 1.16, 0.84, 1.58, -2.05, -0.65),
                        new Block(Block.Sort.UNDER, "engine", 0.8, 0.36, 0.9, -2.98, -2.15)));
    }
}
