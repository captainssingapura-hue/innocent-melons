package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Leaning;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** The usual sheets of what a family drives and what one rides, in metres, kilograms, newtons and radians. */
record OnRoads() {

    /** A family's car: 4.45 m long, driven at the front, 17 cm clear of the road. */
    Sheet car() {
        final Tyre tyre = new Tyre(0.316, 0.205);
        return new Sheet(new Weight(1_525, 0.54, 1_950, 0.58), new Carried.OnWheels(List.of(
                new Axle(0, 1.55, tyre, new Springs(Springs.Hung.APART, 26_000, 25_000, 0.09, 0.08).on(
                        new Dampers(0.4, 0.75))).driven(false)
                        .steered(Math.toRadians(35)),
                new Axle(2.65, 1.55, tyre, new Springs(Springs.Hung.APART, 24_000, 12_000, 0.09, 0.08).on(
                        new Dampers(0.35, 0.65)))), 0.58,
                new Handling(1, 10), false), Optional.of(new Power(100_000, 5, 0.66, 0.011)), List.of(
                        new Block(Block.Sort.BODY, "body", 1.8, 0.17, 0.92, -3.57, 0.88),
                        new Block(Block.Sort.CABIN, "cabin", 1.5, 0.92, 1.46, -2.95, -0.75)));
    }

    /** One for bad roads: 27 cm clear, all its wheels driven, both axles locking and joined, its back one a beam. */
    Sheet offRoadCar() {
        final Tyre tyre = new Tyre(0.39, 0.265);
        return new Sheet(new Weight(2_200, 0.75, 2_900, 0.82), new Carried.OnWheels(List.of(
                new Axle(0, 1.62, tyre, new Springs(Springs.Hung.APART, 30_000, 20_000, 0.13, 0.13).on(
                        new Dampers(0.45, 0.75))).driven(true)
                        .steered(Math.toRadians(35)),
                new Axle(2.85, 1.62, tyre, new Springs(Springs.Hung.TOGETHER, 34_000, 10_000, 0.15, 0.17).on(
                        new Dampers(0.4, 0.7))).driven(true)), 0.5, new Handling(0.9, 9), true),
                Optional.of(new Power(150_000, 4.5, 1.1, 0.014)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 1.1, 0.27, 0.48, -3.2, 0.35),
                        new Block(Block.Sort.BODY, "body", 1.9, 0.48, 1.12, -3.65, 0.72),
                        new Block(Block.Sort.CABIN, "cabin", 1.62, 1.12, 1.86, -3.6, -0.8)));
    }

    /** A road motorcycle, its rider on it. */
    Sheet motorcycle() {
        return new Sheet(new Weight(300, 0.65, 470, 0.72), new Carried.OnWheels(List.of(fork(), driven()), 0.48,
                handling(), false, Optional.of(new Leaning(6, 14, 1, Math.toRadians(120), Math.toRadians(150),
                        Math.toRadians(42), 0.5, 1.07)), List.of()), Optional.of(new Power(70_000, 8, 0.5, 0.02)),
                ridden());
    }

    /** The same made fast to a sidecar on its right, whose wheel is a little ahead of its back one. */
    Sheet sidecarOutfit() {
        final Axle side = new Axle(1.25, List.of(1.15), new Tyre(0.3, 0.1), false, false, 0,
                new Springs(Springs.Hung.APART, 9_000, 0, 0.06, 0.05));
        return new Sheet(new Weight(400, 0.62, 590, 0.66), new Carried.OnWheels(List.of(fork(), side, driven()), 0.36,
                handling(), false), Optional.of(new Power(50_000, 5, 0.9, 0.022)),
                Stream.concat(ridden().stream(), Stream.of(
                        new Block(Block.Sort.UNDER, "sidecar's frame", new Spot(0.25, 0.2,
                                -1.75), new Spot(1.05, 0.3, 0)),
                        new Block(Block.Sort.LOAD, "sidecar", new Spot(0.45, 0.3, -1.75),
                                new Spot(1.03, 0.9, 0.1)))).toList());
    }

    private Axle fork() {
        return new Axle(0, List.of(0.0), new Tyre(0.33, 0.11), false, false, Math.toRadians(35),
                new Springs(Springs.Hung.APART, 18_000, 0, 0.09, 0.05));
    }

    private Axle driven() {
        return new Axle(1.5, List.of(0.0), new Tyre(0.32, 0.16), true, false, 0,
                new Springs(Springs.Hung.APART, 26_000, 0, 0.08, 0.05));
    }

    private Handling handling() {
        return new Handling(1.1, 0.12, 0.7, 9, 0.5, 1.5, 4, 0.15);
    }

    /** The boxes of a motorcycle and whoever is on it. */
    private List<Block> ridden() {
        return List.of(new Block(Block.Sort.BODY, "body", 0.42, 0.17, 0.82, -1.95, -0.36),
                new Block(Block.Sort.UNDER, "bars", 0.8, 0.95, 1.08, -0.5, -0.32),
                new Block(Block.Sort.RIDER, "rider", 0.6, 0.82, 1.82, -1.2, -0.6));
    }
}
