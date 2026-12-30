package melons.innocent.core.onboard;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** A small aeroplane on three wheels, the one that is steered behind. */
final class Small {

    /** A small aeroplane of 2,400 kilograms, its wing over it, its propeller ahead. */
    Sheet sheet() {
        final Section wing = new Section(6.1, Math.toRadians(-4), Math.toRadians(18.5), 0.0085, -0.06);
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.009, 0);
        final double quarter = Math.toRadians(25);
        final Turbine fed = new Turbine(1, 507_000, 410_000, 480);
        return new Sheet(new Weight(2_400, 1.72, 2_800, 1.75, List.of(new Lump("engine", 230, new Spot(0, 1.6, 2.8)),
                new Lump("left wing", 310, new Spot(-3, 2.4, 0)), new Lump("right wing", 310, new Spot(3, 2.4, 0)))),
                new Carried.OnWings(List.of(new Wing(new Spot(0, 2.42, 0.1), new Spot(7.93, 2.56, 0.1), 1.9, 1.9, Math
                        .toRadians(2), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.1, 0.56, 0.28, Math
                                .toRadians(38), 0), new Hinge(Hinge.By.ROLL, 0.58, 0.97, 0.25, quarter, quarter))),
                        new Wing(new Spot(0, 1.95, -5.95), new Spot(2.55, 1.95, -5.95), 1.3, 1.3, 0, plain, true, true,
                                List.of(new Hinge(Hinge.By.PITCH, 0, 1, 0.42, quarter, quarter))),
                        new Wing(new Spot(0, 1.7, -5.7), new Spot(0, 3.55, -6), 1.9, 1, 0, plain, false, true, List.of(
                                new Hinge(Hinge.By.YAW, 0, 1, 0.45, quarter, quarter)))), List.of(new Feathered(new Fan(
                                        new Spot(0, 1.62, 3.72), new Spot(0, 0, 1), 1.28, 3, 0.66, 0, -1, 75, 11,
                                        4_000), 0.7, 209)), new Airspeeds(28.5, 24.8, 38, 58, 77), new Flown(77, 1, 1,
                                                5.5, 6, 0.3, 0.26, 0.49), fed, List.of(leg(-1.5, 0.75, 0.4, false),
                                                        leg(1.5, 0.75, 0.4, false), leg(0, -6.3, 1.17, true))),
                                                                Optional.of(new Power(fed.limit(), 0,
                                                        1.35, 0)), List.of(new Block(Block.Sort.CABIN, "cabin", 1.3,
                                                                0.9, 2.4, -2.3, 3.6), new Block(Block.Sort.BODY,
                                                                        "hind body", 0.9, 1.1, 2.2, -6.6, -2.3)));
    }

    private Leg leg(final double across, final double along, final double up, final boolean steers) {
        return new Leg(new Spot(across, up, along), steers ? 0.15 : 0.4, 0.1, 0.2, steers, !steers);
    }
}
