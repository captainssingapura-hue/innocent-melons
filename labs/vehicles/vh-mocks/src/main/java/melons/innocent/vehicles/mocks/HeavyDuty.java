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

/**
 * The sheets of heavy pickups, in metres, kilograms, newtons and radians: on a ladder frame, with a live axle at either
 * end and every wheel driven, as the built chassis is, whose wheelbase and weight the first has.
 */
record HeavyDuty() {

    /** Three quarters of a ton: four doors and a short bed. */
    Sheet pickup() {
        final Tyre tyre = new Tyre(0.42, 0.275);
        return pickup(List.of(front(tyre), new Axle(4.059, 1.73, tyre, back(78_000)).driven(true)),
                new Weight(2_930, 0.88, 4_500, 1), 0.59, -5.12);
    }

    /** A ton and more: a long bed, over two wheels at either end of its back axle. */
    Sheet dually() {
        final Tyre tyre = new Tyre(0.41, 0.235);
        return pickup(List.of(front(tyre), new Axle(4.47, 1.84, tyre, back(125_000)).twinned(0.29).driven(true)),
                new Weight(3_550, 0.9, 6_350, 1.08), 0.56, -5.68);
    }

    private Axle front(final Tyre tyre) {
        return new Axle(0, 1.74, tyre, new Springs(Springs.Hung.TOGETHER, 52_000, 14_000, 0.12, 0.13).on(new Dampers(
                0.4, 0.7))).driven(true).steered(Math.toRadians(37));
    }

    private Springs back(final double rate) {
        return new Springs(Springs.Hung.TOGETHER, rate, 4_000, 0.12, 0.13).on(new Dampers(0.35, 0.6, 0.05));
    }

    private Sheet pickup(final List<Axle> axles, final Weight weight, final double front, final double end) {
        return new Sheet(weight, new Carried.OnWheels(axles, front, new Handling(0.82, 8), true),
                Optional.of(new Power(320_000, 5, 1.7, 0.013).upTo(47)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 0.96, 0.4, 0.56, end + 0.1, 0.8),
                        new Block(Block.Sort.BODY, "body", 2.02, 0.56, 1.36, -2.9, 1.02),
                        new Block(Block.Sort.CABIN, "cabin", 1.8, 1.36, 2.02, -2.88, -0.42),
                        new Block(Block.Sort.LOAD, "bed", 2.02, 0.62, 1.44, end, -2.95)));
    }
}
