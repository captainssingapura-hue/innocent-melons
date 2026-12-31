package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Fin;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hub;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** The sheet of what flies on two large rotors, one over the other, in metres, kilograms, newtons, radians. */
record CoaxialRotored() {

    /** How high each hub is, on a shaft that stands upright at its nought; how far a blade reaches. */
    private static final double UPPER = 4.7;
    private static final double LOWER = 3.4;
    private static final double REACH = 7.25;

    /**
     * One for two side by side, on two turbines: the figures of a Ka-52. As published: how far its rotors reach and how
     * many blades each has; its hull's length and, from how long it is with them turning, where they are on it; its
     * height and its wings' span; its greatest weight, its engines' power, how fast it goes and climbs. What it weighs
     * empty is told in more ways than one. How far apart its rotors are, how wide their blades, how fast they turn, how
     * far apart its wheels are, its fuel, and how fast it goes back and aside, are from memory; what its gearbox bears,
     * how it is balanced, sprung and damped, and what the air makes of it, are estimates.
     */
    Sheet helicopter() {
        final Turbine fed = new Turbine(2, 1_765_000, 3_100_000, 1_487);
        return new Sheet(new Weight(9_800, 1.9, 10_800, 1.7, List.of(new Lump("engines", 900, new Spot(0, 2.4, -0.4)),
                new Lump("tail", 250, new Spot(0, 2.1, -6)), new Lump("fuel", 1_300, new Spot(0, 1.3, -0.4)))),
                new Carried.ByCoaxial(rotor(UPPER, 1), rotor(LOWER, -1), new Hub(0.22, 70_000, 0.07, 0.3), fins(), Math
                        .toRadians(25), new Flown(83.3, 25, 22, 12, 6, 1.2, Math.toRadians(22), Math.toRadians(45)),
                        fed, legs()), Optional.of(new Power(fed.limit(), 0, 2.9, 0)), Stream.of(body(), tail(),
                                wheels(), new Swept("upper rotor", new Spot(0, UPPER, 0), 0, 5.1, 7.1, 3.55).blocks(),
                                        new Swept( "lower rotor", new Spot(0, LOWER, 0), 0, 5.1, 7.1,
                                                3.55).blocks()).flatMap( List::stream).toList());
    }

    private Feathered rotor(final double high, final int way) {
        return new Feathered(new Fan(new Spot(0, high, 0), new Spot(0, 1, 0), REACH, 3, 1.59, -0.05, way, 450, 4_000,
                56_000), 0.38, 31.4);
    }

    private List<Fin> fins() {
        final Spot aside = new Spot(1, 0, 0);
        return List.of(new Fin(new Spot(0, 2.3, -8), aside, 2.2), new Fin(new Spot(-1.69, 2.4, -6.5), aside, 1.1),
                new Fin(new Spot(1.69, 2.4, -6.5), aside, 1.1));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cockpit", 2, 0.72, 2.75, 1, 4.78),
                new Block(Block.Sort.BODY, "hull", 1.5, 0.7, 2.7, -3, 1),
                new Block(Block.Sort.UNDER, "gearbox", 0.88, 2.7, 3.25, -1.6, 1),
                new Block(Block.Sort.UNDER, "left engine", new Spot(-1.51, 2.04, -1.9), new Spot(-0.75, 2.8, 0.9)),
                new Block(Block.Sort.UNDER, "right engine", new Spot(0.75, 2.04, -1.9), new Spot(1.51, 2.8, 0.9)),
                new Block(Block.Sort.WING, "left wing", new Spot(-3.67, 1.62, -0.9), new Spot(-0.75, 1.9, 0.3)),
                new Block(Block.Sort.WING, "right wing", new Spot(0.75, 1.62, -0.9), new Spot(3.67, 1.9, 0.3)));
    }

    private List<Block> tail() {
        return List.of(new Block(Block.Sort.WING, "tail boom", 0.64, 1.1, 2.4, -7.2, -3),
                new Block(Block.Sort.WING, "fin", 0.24, 1.1, 3.5, -8.75, -7.2),
                new Block(Block.Sort.WING, "tailplane", 3.3, 2.4, 2.52, -6.9, -6.1),
                new Block(Block.Sort.WING, "left end plate", new Spot(-1.73, 1.65, -7), new Spot(-1.65, 3.1, -6)),
                new Block(Block.Sort.WING, "right end plate", new Spot(1.65, 1.65, -7), new Spot(1.73, 3.1, -6)));
    }

    /** Those wheels: the ones under its nose trail. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.335, 0.37, -1.3), 0.37, 0.11, 0.28, false, true), new Leg(new Spot(1.335,
                0.37, -1.3), 0.37, 0.11, 0.28, false, true), new Leg(new Spot(0, 0.22, 3.6), 0.22, 0.09, 0.22, true,
                        false));
    }

    /** One on each side and two together under its nose. */
    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.465, 0, -1.67), new Spot(-1.205, 0.74,
                -0.93)), new Block(Block.Sort.UNDER, "right wheel", new Spot(1.205, 0, -1.67), new Spot(1.465, 0.74,
                        -0.93)), new Block(Block.Sort.UNDER, "nose wheels", 0.4, 0, 0.44, 3.38, 3.82));
    }
}
