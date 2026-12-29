package melons.innocent.vehicles.mocks;

import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/**
 * The usual sheets of what carries loads and crowds, in metres, kilograms, newtons and radians. A truck is on springs
 * of leaves, which rub; a bus and a trailer on air.
 */
record Heavy() {

    /** How far apart two wheels side by side on one end of an axle are, middle to middle. */
    private static final double TWIN = 0.34;

    /** A truck with a body of its own: two driven axles at the back, twice as heavy laden and more. */
    Sheet truck() {
        final Tyre tyre = new Tyre(0.507, 0.29);
        final Springs back = new Springs(Springs.Hung.TOGETHER, 330_000, 60_000, 0.1, 0.12).on(new Dampers(0.25,
                0.4, 0.1));
        return new Sheet(new Weight(10_500, 1.1, 26_000, 1.7), new Carried.OnWheels(List.of(
                new Axle(0, 2.05, tyre, new Springs(Springs.Hung.TOGETHER, 210_000, 20_000, 0.1, 0.1).on(
                        new Dampers(0.35, 0.6, 0.06)))
                        .steered(Math.toRadians(42)),
                new Axle(4.6, 1.84, tyre, back).twinned(TWIN).driven(true),
                new Axle(5.95, 1.84, tyre, back).twinned(TWIN).driven(true)), 0.45,
                new Handling(0.7, 0.1, 0.6, 6.5, 0.5, 2, 6, 0.25), true),
                Optional.of(new Power(300_000, 2.5, 6, 0.007).upTo(25)), List.of(
                        new Block(Block.Sort.UNDER, "frame", 0.9, 0.62, 1.1, -7.6, -0.7),
                        new Block(Block.Sort.CABIN, "cab", 2.5, 0.5, 2.95, -0.7, 1.4),
                        new Block(Block.Sort.LOAD, "body", 2.5, 1.1, 3.4, -7.8, -0.85)));
    }

    /** A city's bus: 12 m long, two axles, its floor low, on air. */
    Sheet bus() {
        final Tyre tyre = new Tyre(0.48, 0.285);
        return new Sheet(new Weight(12_000, 1, 18_000, 1.25), new Carried.OnWheels(List.of(
                new Axle(0, 2.1, tyre, new Springs(Springs.Hung.TOGETHER, 160_000, 60_000, 0.08, 0.08))
                        .steered(Math.toRadians(52)),
                new Axle(5.9, 1.86, tyre, new Springs(Springs.Hung.TOGETHER, 280_000, 80_000, 0.08, 0.08))
                        .twinned(TWIN).driven(false)), 0.35, new Handling(0.75, 0.1, 0.6, 7, 0.6, 2, 6, 0.25), false),
                Optional.of(new Power(210_000, 1.8, 6.5, 0.007).upTo(22)), List.of(
                        new Block(Block.Sort.BODY, "body", 2.55, 0.32, 1.2, -9.3, 2.7),
                        new Block(Block.Sort.CABIN, "saloon", 2.5, 1.2, 2.8, -9.2, 2.6),
                        new Block(Block.Sort.UNDER, "roof", 2.55, 2.8, 3.05, -9.3, 2.7)));
    }

    /**
     * A bus with a second floor over all of the first, for more to ride along no more of the street: three axles, the
     * middle one driven.
     */
    Sheet doubleDecker() {
        final Tyre tyre = new Tyre(0.48, 0.285);
        final Springs air = new Springs(Springs.Hung.TOGETHER, 280_000, 130_000, 0.08, 0.08);
        return new Sheet(new Weight(16_500, 1.25, 25_500, 1.6), new Carried.OnWheels(List.of(
                new Axle(0, 2.12, tyre, new Springs(Springs.Hung.TOGETHER, 210_000, 110_000, 0.08, 0.08))
                        .steered(Math.toRadians(50)),
                new Axle(5.75, 1.86, tyre, air).twinned(TWIN).driven(false), new Axle(7.1, 2.12, tyre, air)), 0.3,
                new Handling(0.75, 0.1, 0.5, 7, 0.6, 2, 6, 0.25), false),
                Optional.of(new Power(230_000, 1.7, 7.5, 0.007).upTo(20)), List.of(
                        new Block(Block.Sort.BODY, "body", 2.55, 0.3, 1.18, -9.25, 2.7),
                        new Block(Block.Sort.CABIN, "saloon", 2.5, 1.18, 2.2, -9.15, 2.6),
                        new Block(Block.Sort.UNDER, "waist", 2.55, 2.2, 2.86, -9.25, 2.7),
                        new Block(Block.Sort.LOAD, "upper saloon", 2.5, 2.86, 3.96, -9.15, 2.6),
                        new Block(Block.Sort.UNDER, "roof", 2.55, 3.96, 4.32, -9.25, 2.7)));
    }

    /** One that is drawn by its front: three axles under its back, a box on it; its nought under its hitch. */
    Sheet trailer() {
        final Tyre tyre = new Tyre(0.507, 0.29);
        final Springs air = new Springs(Springs.Hung.TOGETHER, 300_000, 60_000, 0.1, 0.1);
        return new Sheet(new Weight(6_500, 1.2, 34_000, 2.1), new Carried.OnWheels(List.of(
                new Axle(6.4, 1.84, tyre, air).twinned(TWIN), new Axle(7.7, 1.84, tyre, air).twinned(TWIN),
                new Axle(9, 1.84, tyre, air).twinned(TWIN)), 0.3, new Handling(0.7, 0.1, 0, 5, 0.5, 2, 6, 0.25),
                false, Optional.empty(), List.of(new Hitch(0, 1.15, false, Hitch.Sort.PLATE))), Optional.empty(),
                        List.of( new Block(Block.Sort.UNDER, "frame", 1, 1.15, 1.35, -11.9, 0.7),
                        new Block(Block.Sort.UNDER, "legs", 1.9, 0.3, 1.15, -2.45, -2.25),
                        new Block(Block.Sort.LOAD, "box", 2.5, 1.35, 3.95, -12.1, 0.9)));
    }
}
