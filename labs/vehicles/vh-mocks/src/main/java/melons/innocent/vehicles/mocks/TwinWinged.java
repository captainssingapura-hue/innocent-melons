package melons.innocent.vehicles.mocks;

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

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** The sheet of what flies on wings with an engine on each of them, in metres, kilograms, newtons and radians. */
record TwinWinged() {

    /** How high its wings are, and how far they reach to either side; how deep they are; how far out its engines are.
     * */
    private static final double HIGH = 2.95;
    private static final double REACH = 9.905;
    private static final double DEEP = 1.97;
    private static final double OUT = 2.75;

    /**
     * One for short strips that carries nineteen: the figures of a de Havilland Canada DHC-6 Twin Otter of the 300
     * kind.
     * As published: how far its wings reach, how heavy it may be, its engines and their power, and how much of a strip
     * it needs. How long, high and large its wings and tail are, how fast it stalls and is never to go, and where its
     * wheels are, are from memory; how it is balanced and what the air makes of it are estimates.
     */
    Sheet twinOtter() {
        final Turbine fed = new Turbine(2, 507_000, 924_000, 1_150);
        return new Sheet(new Weight(4_700, 1.95, 5_670, 1.95, List.of(new Lump("left engine", 260, new Spot(-OUT, 2.75,
                1.4)), new Lump("right engine", 260, new Spot(OUT, 2.75, 1.4)), new Lump("left wing", 330, new
                        Spot(-4.6, HIGH, 0)), new Lump("right wing", 330, new Spot(4.6, HIGH, 0)), new Lump("tanks",
                                800, new Spot(0, 1.1, 0)), new Lump("tail", 190, new Spot(0, 3, -8.4)))), new
                                        Carried.OnWings(wings(), List.of(propeller(-OUT), propeller(OUT)), new
                                                Airspeeds(35.5, 29, 52, 72, 87),
                                        new Flown(87, 1, 1, 7, 6, 0.3, Math.toRadians(15), Math.toRadians(28)), fed,
                                        legs()), Optional.of(new Power(fed.limit(), 0, 1.15, 0)), Stream.of(body(),
                                                surfaces(), wheels()).flatMap(List::stream).toList());
    }

    private Feathered propeller(final double out) {
        return new Feathered(new Fan(new Spot(out, 2.78, 2.45), new Spot(0, 0, 1), 1.295, 3, 0.72, 0, -1, 85, 12,
                5_000), 0.7, 230);
    }

    /** Two under its middle, and one under its nose, which the pedals steer. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.86, 0.45, -0.62), 0.45, 0.12, 0.24, false, true), new Leg(new Spot(1.86,
                0.45, -0.62), 0.45, 0.12, 0.24, false, true), new Leg(new Spot(0, 0.36, 3.9), 0.36, 0.1, 0.2, true,
                        false));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-4), Math.toRadians(20.5), 0.0085, -0.06);
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.0095, 0);
        return List.of(new Wing(new Spot(0, HIGH, 0.12), new Spot(REACH, HIGH + 0.45, 0.12), DEEP, DEEP, Math.toRadians(
                2.5), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.09, 0.62, 0.4, Math.toRadians(42), 0),
                        new Hinge(Hinge.By.ROLL, 0.64, 0.98, 0.26, Math.toRadians(17), Math.toRadians(24)))),
                new Wing(new Spot(0, 3.45, -8.35), new Spot(3.15, 3.45, -8.35), 1.6, 1.3, Math.toRadians(0.8), plain,
                        true, true, List.of(new Hinge(Hinge.By.PITCH, 0.05, 1, 0.42, Math.toRadians(20),
                                Math.toRadians(28)))),
                new Wing(new Spot(0, 2.6, -7.75), new Spot(0, 5.9, -8.75), 2.9, 1.55, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.05, 1, 0.42, Math.toRadians(25), Math.toRadians(25)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cabin", 1.72, 1.02, 2.82, -3.6, 3.2),
                new Block(Block.Sort.BODY, "nose", 1.4, 1.05, 2, 3.2, 6.1),
                new Block(Block.Sort.BODY, "hind body", 1.2, 1.35, 2.8, -6.6, -3.6), new Block(Block.Sort.BODY, "tail",
                        0.5, 1.95, 2.75, -9.4, -6.6), new Block(Block.Sort.BODY, "left nacelle", new Spot(-OUT - 0.4,
                                2.4, -0.9), new Spot(-OUT + 0.4, HIGH, 2.4)), new Block(Block.Sort.BODY,
                                        "right nacelle", new Spot(OUT - 0.4, 2.4, -0.9), new Spot(OUT + 0.4, HIGH,
                                                2.4)));
    }

    private List<Block> surfaces() {
        return List.of(new Block(Block.Sort.WING, "wing", 2 * REACH, HIGH, HIGH + 0.45, -1.36, 0.62),
                new Block(Block.Sort.WING, "tailplane", 6.3, 3.36, 3.54, -9.55, -7.95),
                new Block(Block.Sort.WING, "fin's foot", 0.2, 2.75, 3.36, -9.4, -7.1),
                new Block(Block.Sort.WING, "fin", 0.2, 3.54, 5.9, -9.9, -7.1));
    }

    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "left wheel", new Spot(-2, 0, -1.07), new Spot(-1.72, 0.9, -0.17)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(1.72, 0, -1.07), new Spot(2, 0.9, -0.17)),
                new Block(Block.Sort.UNDER, "nose wheel", 0.2, 0, 0.72, 3.54, 4.26));
    }
}
