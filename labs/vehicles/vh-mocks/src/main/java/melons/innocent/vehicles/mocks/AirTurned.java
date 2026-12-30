package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** The sheet of what the air turns a rotor over, in metres, kilograms, newtons and radians, said level as it flies. */
record AirTurned() {

    private static final double WATTS = 84_000;
    /** How high its middle of mass is; and its rotor's hub, and how far behind that. */
    private static final double MIDDLE = 1.05;
    private static final double HUB = 2.62;
    private static final double BEHIND = 0.32;
    /** How far to either side the outer two of its fins stand. */
    private static final double OUT = 0.83;

    /**
     * A light open gyroplane: whoever flies it and one behind, one after the other in the open, the rotor on a mast at
     * their backs, the engine behind that pushing, and the tail on a tube under the propeller. Our own, about as large
     * and as heavy as such are; every figure of it an estimate.
     */
    Sheet gyroplane() {
        final Blown over = new Blown(new Fan(new Spot(0, HUB, -BEHIND), new Spot(0, 1, 0), 4.2, 2, 0.44, 0.06, 1, 40,
                200, 1_000), Math.atan2(BEHIND, HUB - MIDDLE), Math.toRadians(9), 23);
        final Feathered propeller = new Feathered(new Fan(new Spot(0, 1.25, -1.28), new Spot(0, 0, 1), 0.83, 3, 0.36, 0,
                1, 6, 0.6, 600), 0.7, 250);
        return new Sheet(new Weight(420, MIDDLE, 580, MIDDLE, List.of(new Lump("whoever flies it", 85, new Spot(0, 1.1,
                0.9)), new Lump("engine and propeller", 95, new Spot(0, 1.25, -0.8)), new Lump("tail", 14, new Spot(0,
                        0.8, -2.3)))), new Carried.OnWings(tail(), List.of(propeller), new Airspeeds(15, 14, 23, 30,
                                48), new Flown(48, 1, 1, 4, 5, 0.8, Math.toRadians(15), Math.toRadians(35)),
                                new Piston(WATTS, 50), legs(), 3.5, Optional.of(over)), Optional.of(new Power(WATTS, 0, 0.75,
                                        0)), Stream.concat(body().stream(), wheels().stream()).toList());
    }

    /** One that lies, and three that stand on it, the pedals turning a rudder on each. */
    private List<Wing> tail() {
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.0095, 0);
        final List<Hinge> rudder = List.of(new Hinge(Hinge.By.YAW, 0.08, 1, 0.45, Math.toRadians(28), Math.toRadians(
                28)));
        return List.of(new Wing(new Spot(0, 0.44, -2.15), new Spot(OUT, 0.44, -2.15), 0.38, 0.36, 0, plain, true, true,
                List.of()), new Wing(new Spot(0, 0.44, -2.15), new Spot(0, 1.6, -2.25), 0.5, 0.36, 0, plain, false,
                        true, rudder), new Wing(new Spot(OUT, 0.44, -2.15), new Spot(OUT, 1.3, -2.2), 0.42, 0.32, 0,
                                plain, true, true, rudder));
    }

    /** A small one before, which the pedals steer, and two behind, which are braked. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(0, 0.16, 1.28), 0.16, 0.05, 0.12, true, false), new Leg(new Spot(-0.95, 0.2,
                -BEHIND), 0.2, 0.06, 0.16, false, true), new Leg(new Spot(0.95, 0.2, -BEHIND), 0.2, 0.06, 0.16, false,
                        true));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.BODY, "pod", 0.72, 0.31, 0.86, -0.18, 1.9),
                new Block(Block.Sort.RIDER, "rider", 0.6, 0.86, 1.78, 0.56, 1.16),
                new Block(Block.Sort.BODY, "second seat", 0.44, 0.86, 1.6, -0.14, 0.48),
                new Block(Block.Sort.UNDER, "mast", 0.14, 0.31, 2.5, -0.42, -0.26),
                new Block(Block.Sort.UNDER, "engine", 0.78, 0.94, 1.56, -1.22, -0.44),
                new Block(Block.Sort.UNDER, "boom", 0.1, 0.31, 0.41, -2.67, -0.44),
                new Block(Block.Sort.WING, "tail", 1.7, 0.42, 1.62, -2.53, -1.92));
    }

    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "nose wheel", 0.12, 0, 0.32, 1.12, 1.44),
                new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.01, 0, -0.52), new Spot(-0.89, 0.4, -0.12)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(0.89, 0, -0.52), new Spot(1.01, 0.4, -0.12)));
    }
}
