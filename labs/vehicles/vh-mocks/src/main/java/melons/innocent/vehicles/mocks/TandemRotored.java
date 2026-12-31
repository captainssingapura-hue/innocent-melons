package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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

/** The sheet of what flies on two large rotors, one behind the other, in metres, kilograms, newtons, radians. */
record TandemRotored() {

    /** How far ahead of its middle one hub is, and behind it the other; how far a blade reaches. */
    private static final double APART = 5.925;
    private static final double REACH = 9.145;
    /** How high each hub is, and how far its shaft leans ahead. */
    private static final double FRONT = 4.35;
    private static final double REAR = 5.45;
    private static final double FRONT_LEANS = Math.toRadians(9);
    private static final double REAR_LEANS = Math.toRadians(4);

    /**
     * One for two at its controls, a crew and thirty-three more, on two turbines: the figures of a Chinook (CH-47F).
     * As published: how far its rotors reach and, from how long it is with them turning, how far apart they are; its
     * hull's length, its width and height; its greatest weight and what it weighs empty, its engines' power, how fast
     * it goes and climbs. Its blades' width, how fast they turn, how their shafts lean, what its gearbox bears and its
     * fuel are from memory; how high the hub ahead is, how it is balanced, sprung and damped, and what the air makes
     * of it, are estimates.
     */
    Sheet helicopter() {
        final Turbine fed = new Turbine(2, 3_562_000, 5_593_000, 3_100);
        return new Sheet(new Weight(15_000, 2.1, 24_494, 1.9, List.of(new Lump("engines", 1_000, new Spot(0, 3.3,
                -5.6)), new Lump("fuel", 2_800, new Spot(0, 1, -0.3)))), new Carried.ByTandem(rotor(new Spot(0, FRONT,
                        APART), FRONT_LEANS, -1), rotor(new Spot(0, REAR, -APART), REAR_LEANS, 1), new Hub(0.28,
                                120_000, 0.08, 0.3), List.of(new Fin(new Spot(0, 4.1, -5.9), new Spot(1, 0, 0), 5),
                                        new Fin(new Spot(0, 3.5, 5.6), new Spot(1, 0, 0), 1.6)), new Flown(83.9, 18,
                                                20, 7.7, 5, 0.5, Math.toRadians(18), Math.toRadians(35)), fed, legs()),
                Optional.of(new Power(fed.limit(), 0, 4.4, 0)), Stream.of(body(), wheels(), round()).flatMap(
                        List::stream).toList());
    }

    /** What its rotors go round in: behind the one ahead, that is what the other goes round in already. */
    private List<Block> round() {
        final Stream<Block> front = new Swept("front rotor", new Spot(0, FRONT, APART), FRONT_LEANS, 6.5, 8.95, 4.45)
                .blocks().stream().filter(block -> !"front rotor behind".equals(block.name()));
        return Stream.concat(front, new Swept("rear rotor", new Spot(0, REAR, -APART), REAR_LEANS, 6.5, 8.95, 4.45)
                .blocks().stream()).toList();
    }

    private Feathered rotor(final Spot at, final double leans, final int way) {
        return new Feathered(new Fan(at, new Spot(0, Math.cos(leans), Math.sin(leans)), REACH, 3, 2.44, -0.05, way,
                1_250, 13_500, 119_000), 0.38, 23.56);
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cockpit", 2.36, 0.55, 2.75, 5.1, 7.9),
                new Block(Block.Sort.BODY, "cabin", 2.6, 0.5, 2.95, -6.2, 5.1),
                new Block(Block.Sort.UNDER, "front pylon", 1.24, 2.95, 4.05, 4.1, 6.76),
                new Block(Block.Sort.WING, "rear pylon", 1.16, 2.95, 5.38, -7.98, -3.3),
                new Block(Block.Sort.UNDER, "left engine", new Spot(-1.55, 2.96, -7), new Spot(-0.7, 3.8, -4.3)),
                new Block(Block.Sort.UNDER, "right engine", new Spot(0.7, 2.96, -7), new Spot(1.55, 3.8, -4.3)),
                new Block(Block.Sort.UNDER, "left sponson", new Spot(-1.89, 0.61, -4.4), new Spot(-1.3, 1.5, 3.5)),
                new Block(Block.Sort.UNDER, "right sponson", new Spot(1.3, 0.61, -4.4), new Spot(1.89, 1.5, 3.5)));
    }

    /** Those wheels: the ones behind trail. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.6, 0.3, 3), 0.3, 0.1, 0.25, false, true), new Leg(new Spot(1.6, 0.3, 3), 0.3,
                0.1, 0.25, false, true), new Leg(new Spot(-1.6, 0.3, -3.86), 0.3, 0.1, 0.25, true, false), new Leg(new
                        Spot(1.6, 0.3, -3.86), 0.3, 0.1, 0.25, true, false));
    }

    /** Two on each side ahead and one behind. */
    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "front left wheels", new Spot(-1.89, 0, 2.7), new Spot(-1.31, 0.6,
                3.3)), new Block(Block.Sort.UNDER, "front right wheels", new Spot(1.31, 0, 2.7), new Spot(1.89, 0.6,
                        3.3)), new Block(Block.Sort.UNDER, "back left wheel", new Spot(-1.72, 0, -4.16), new Spot(
                                -1.48, 0.6, -3.56)), new Block(Block.Sort.UNDER, "back right wheel", new Spot(1.48, 0,
                                        -4.16), new Spot(1.72, 0.6, -3.56)));
    }
}
