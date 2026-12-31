package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Hub;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** The sheet of what flies on two large rotors on pods that turn, in metres, kilograms, newtons and radians. */
record PodRotored() {

    /** How far out its rotors are, how high their hubs, and how high what their pods turn about. */
    private static final double OUT = 7.1;
    private static final double HIGH = 6.6;
    private static final double PIVOT = 3.95;
    /** How high its wing is, and how far that reaches. */
    private static final double WING = 3.83;
    private static final double REACH = 6.9;
    /** How far out its fins are. */
    private static final double FINS = 2.8;

    /**
     * One for goods and people: the figures of a V-22. As published: how far its rotors reach and how far apart they
     * are, how long and high it is, its engines' power and its greatest weight, and how fast it goes. How large its
     * wings and tail are, how wide its blades and how fast they turn, how far its pods turn, how fast it may sink and
     * where its wheels are, are from memory; how it is balanced, sprung and damped, what its gearbox bears, and what
     * the air makes of it, are estimates.
     */
    Sheet tiltRotor() {
        final Turbine fed = new Turbine(2, 4_586_000, 9_172_000, 4_000);
        return new Sheet(new Weight(19_000, 2.6, 23_900, 2.5, List.of(new Lump("left pod", 1_900, new Spot(-OUT, 4.1,
                0)), new Lump("right pod", 1_900, new Spot(OUT, 4.1, 0)))), new Carried.ByRotors(rotor(-1), rotor(1),
                        new Spot(OUT, PIVOT, 0), Math.toRadians(97.5), new Hub(0.18, 30_000, 0.06, 0.25), wings(), new
                                Flown(128, 12, 15, 12, 4, 0.6, Math.toRadians(12), Math.toRadians(45)), fed, legs()),
                Optional.of(new Power(fed.limit(), 0, 3.2, 0)), Stream.of(body(), surfaces(), under()).flatMap(
                        List::stream).toList());
    }

    private Feathered rotor(final int side) {
        return new Feathered(new Fan(new Spot(side * OUT, HIGH, 0), new Spot(0, 1, 0), 5.8, 3, 1.9, -0.1, side, 700,
                4_500, 135_000), 1.15, 41.6);
    }

    /** Its wing, its tailplane and its two fins. */
    private List<Wing> wings() {
        final Section wing = new Section(5.9, Math.toRadians(-3), Math.toRadians(17), 0.011, -0.05);
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.009, 0);
        final List<Hinge> flaps = List.of(new Hinge(Hinge.By.FLAPS, 0.15, 0.56, 0.27, Math.toRadians(35), 0),
                new Hinge(Hinge.By.ROLL, 0.58, 0.93, 0.27, Math.toRadians(20), Math.toRadians(20)));
        return List.of(new Wing(new Spot(0, WING, 0.57), new Spot(REACH, WING, 0.57), 2.5, 2.5, Math.toRadians(2), wing,
                true, false, flaps),
                new Wing(new Spot(0, 3.6, -9.25), new Spot(FINS, 3.6, -9.25), 1.4, 1.4, 0, plain, true, true, List.of(
                        new Hinge(Hinge.By.PITCH, 0.05, 0.95, 0.35, Math.toRadians(20), Math.toRadians(25)))),
                fin(-FINS, plain), fin(FINS, plain));
    }

    private Wing fin(final double out, final Section plain) {
        return new Wing(new Spot(out, 2.95, -9), new Spot(out, 5.2, -9.1), 1.7, 1.3, 0, plain, false, true, List.of(new
                Hinge(Hinge.By.YAW, 0.1, 0.95, 0.3, Math.toRadians(20), Math.toRadians(20))));
    }

    /** Two wheels under its sides, and one under its nose that trails. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.45, 0.45, -2.25), 0.45, 0.13, 0.32, false, true), new Leg(new Spot(1.45,
                0.45, -2.25), 0.45, 0.13, 0.32, false, true), new Leg(new Spot(0, 0.37, 4.55), 0.37, 0.1, 0.28, true,
                        false));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.BODY, "fuselage", 2.5, 0.75, 3.3, -6.9, 4.9),
                new Block(Block.Sort.CABIN, "cockpit", 2.1, 0.85, 2.85, 4.9, 7.2),
                new Block(Block.Sort.BODY, "tail", 1.5, 2.2, 3.5, -10.2, -6.9));
    }

    private List<Block> surfaces() {
        return List.of(new Block(Block.Sort.WING, "tailplane", 5.6, 3.5, 3.7, -10.3, -8.9),
                new Block(Block.Sort.WING, "left fin", new Spot(-2.9, 2.95, -10.3), new Spot(-2.7, 5.2, -8.6)),
                new Block(Block.Sort.WING, "right fin", new Spot(2.7, 2.95, -10.3), new Spot(2.9, 5.2, -8.6)),
                new Block(Block.Sort.WING, "wing", 13, 3.58, 4.08, -1.3, 1.2));
    }

    private List<Block> under() {
        return List.of(new Block(Block.Sort.UNDER, "left nacelle", new Spot(-7.8, 2.35, -1), new Spot(-6.4, 5.95, 1)),
                new Block(Block.Sort.UNDER, "right nacelle", new Spot(6.4, 2.35, -1), new Spot(7.8, 5.95, 1)),
                new Block(Block.Sort.UNDER, "nose wheel", 0.4, 0, 0.74, 4.18, 4.92),
                new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.62, 0, -2.7), new Spot(-1.28, 0.9, -1.8)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(1.28, 0, -2.7), new Spot(1.62, 0.9, -1.8)));
    }
}
