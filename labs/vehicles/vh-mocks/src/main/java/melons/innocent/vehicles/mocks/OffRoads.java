package melons.innocent.vehicles.mocks;

import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** The usual sheets of what works where there is no road, in metres, kilograms, newtons and radians. */
record OffRoads() {

    /** A farm's tractor: no springs, its front axle rocking, its back wheels 1.8 m high. */
    Sheet farmTractor() {
        return new Sheet(new Weight(5_500, 1, 8_500, 1.05), new Carried.OnWheels(List.of(
                new Axle(0, 1.8, new Tyre(0.62, 0.42), new Springs(Springs.Hung.ROCKING, 0, 0, 0.17, 0.17))
                        .driven(false).steered(Math.toRadians(52)),
                new Axle(2.7, 1.85, new Tyre(0.9, 0.58), new Springs(Springs.Hung.FIXED, 0, 0, 0, 0)).driven(true)),
                0.4, new Handling(0.8, 0.05, 0.4, 5, 0.3, 2, 6, 0.2), true, Optional.empty(),
                List.of(new Hitch(3.45, 0.55, true, Hitch.Sort.EYE))), Optional.of(new Power(110_000, 2, 4,
                        0.03).upTo(14)),
                List.of(
                        new Block(Block.Sort.UNDER, "underneath", 0.62, 0.5, 0.95, -3.35, 0.5),
                        new Block(Block.Sort.BODY, "bonnet", 0.85, 0.95, 1.75, -1.55, 0.8),
                        new Block(Block.Sort.CABIN, "cab", 1.25, 0.95, 2.85, -3.15, -1.55)));
    }

    /** A quad, its rider on it. */
    Sheet quad() {
        final Tyre tyre = new Tyre(0.31, 0.24);
        return new Sheet(new Weight(400, 0.65, 540, 0.72), new Carried.OnWheels(List.of(
                new Axle(0, 0.92, tyre, new Springs(Springs.Hung.APART, 11_000, 0, 0.11, 0.09)).driven(true)
                        .steered(Math.toRadians(38)),
                new Axle(1.28, 0.9, tyre, new Springs(Springs.Hung.APART, 13_000, 900, 0.12, 0.1)).driven(true)),
                0.48, new Handling(0.8, 7), true), Optional.of(new Power(33_000, 5, 0.9, 0.03).upTo(30)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 0.4, 0.28, 0.62, -1.4, 0.2),
                        new Block(Block.Sort.BODY, "body", 1.1, 0.62, 0.86, -1.7, 0.42),
                        new Block(Block.Sort.UNDER, "bars", 0.8, 1.02, 1.14, -0.45, -0.28),
                        new Block(Block.Sort.RIDER, "rider", 0.6, 0.86, 1.86, -1.1, -0.5)));
    }

    /** A bulldozer: two tracks, its blade in front; its nought under its middle. */
    Sheet tracked() {
        return new Sheet(new Weight(18_000, 1.05, 18_500, 1.05), new Carried.OnTracks(1.9, 0, 2.7, 0.56, 1, 0.05,
                0.05, 0.9), Optional.of(new Power(130_000, 1.5, 6, 0.05)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 1.3, 0.4, 1, -1.7, 1.6),
                        new Block(Block.Sort.BODY, "bonnet", 1.1, 1, 1.95, -0.05, 1.7),
                        new Block(Block.Sort.CABIN, "cab", 1.6, 1, 3, -1.55, -0.05),
                        new Block(Block.Sort.LOAD, "blade", 3.2, 0.08, 1.2, 2.35, 2.55),
                        new Block(Block.Sort.UNDER, "blade's arms", 2.66, 0.45, 0.6, 1.9, 2.35)));
    }
}
