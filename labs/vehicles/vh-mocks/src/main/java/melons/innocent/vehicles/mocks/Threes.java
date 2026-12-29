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

/** The sheets of what goes on three wheels, one ahead and two behind, in metres, kilograms, newtons and radians. */
record Threes() {

    /** A motorcycle's front with two wheels behind it on a beam, its rider low between them. */
    Sheet motorTrike() {
        return new Sheet(new Weight(600, 0.56, 800, 0.62), new Carried.OnWheels(List.of(
                one(new Tyre(0.33, 0.12), 20_000, 0.09, 0.05),
                new Axle(1.7, 1.12, new Tyre(0.31, 0.24), new Springs(Springs.Hung.TOGETHER, 30_000, 10_000, 0.08,
                        0.06).on(new Dampers(0.35, 0.6))).driven(false)), 0.35, handling(1, 8), false),
                Optional.of(new Power(63_000, 5, 0.7, 0.02)), List.of(
                        new Block(Block.Sort.BODY, "body", 0.44, 0.17, 0.78, -1.5, -0.36),
                        new Block(Block.Sort.UNDER, "bars", 0.84, 0.98, 1.11, -0.62, -0.44),
                        new Block(Block.Sort.RIDER, "rider", 0.6, 0.78, 1.78, -1.25, -0.65),
                        new Block(Block.Sort.BODY, "tail", 0.9, 0.36, 0.86, -2.12, -1.5)));
    }

    /** One that carries: the same front, small, and an open box on leaves behind its rider. */
    Sheet cargoTrike() {
        return new Sheet(new Weight(395, 0.62, 800, 0.78), new Carried.OnWheels(List.of(
                one(new Tyre(0.29, 0.1), 15_000, 0.08, 0.05),
                new Axle(2.2, 1.06, new Tyre(0.28, 0.13), new Springs(Springs.Hung.TOGETHER, 30_000, 0, 0.08, 0.06).on(
                        new Dampers(0.25, 0.4, 0.1))).driven(false)), 0.38, handling(0.85, 6), false),
                Optional.of(new Power(9_500, 2.5, 0.95, 0.022).upTo(17)), List.of(
                        new Block(Block.Sort.BODY, "body", 0.4, 0.2, 0.78, -1.22, -0.34),
                        new Block(Block.Sort.UNDER, "bars", 0.78, 0.98, 1.11, -0.52, -0.34),
                        new Block(Block.Sort.RIDER, "rider", 0.6, 0.78, 1.78, -1.12, -0.52),
                        new Block(Block.Sort.UNDER, "underneath", 0.56, 0.4, 0.66, -2.9, -1.22),
                        new Block(Block.Sort.LOAD, "box", 1.26, 0.66, 1.0, -2.98, -1.3)));
    }

    /** An auto-rickshaw: a tub with a hood over it, its driver in front and two behind, its engine under those. */
    Sheet rickshaw() {
        return new Sheet(new Weight(430, 0.58, 690, 0.7), new Carried.OnWheels(List.of(
                one(new Tyre(0.21, 0.1), 14_000, 0.07, 0.05),
                new Axle(2, 1.14, new Tyre(0.21, 0.1), new Springs(Springs.Hung.APART, 17_000, 0, 0.07, 0.06).on(
                        new Dampers(0.3, 0.5))).driven(false)), 0.33, handling(0.85, 6), false),
                Optional.of(new Power(9_500, 2.5, 1, 0.02).upTo(18)), List.of(
                        new Block(Block.Sort.BODY, "tub", 1.3, 0.2, 0.8, -2.46, -0.34),
                        new Block(Block.Sort.BODY, "nose", 0.6, 0.46, 1.02, -0.34, 0.1),
                        new Block(Block.Sort.CABIN, "hood", 1.24, 0.8, 1.74, -2.44, -0.34)));
    }

    private Axle one(final Tyre tyre, final double rate, final double up, final double down) {
        return new Axle(0, List.of(0.0), tyre, false, false, Math.toRadians(38), new Springs(Springs.Hung.APART, rate,
                0, up, down).on(new Dampers(0.35, 0.6)));
    }

    private Handling handling(final double grip, final double stops) {
        return new Handling(grip, 0.1, 0.62, stops, 0.5, 2, 5, 0.15);
    }
}
