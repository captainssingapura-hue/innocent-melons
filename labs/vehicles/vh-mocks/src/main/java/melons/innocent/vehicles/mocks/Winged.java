package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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

/**
 * The sheet of what flies on wings, in metres, kilograms, newtons and radians. It is said level, as it flies; standing
 * on a wheel at its tail it leans back on that.
 */
record Winged() {

    /** How high its wings are at their roots, and how far they reach to either side. */
    private static final double HIGH = 2.42;
    private static final double REACH = 7.93;
    /** How deep they are. */
    private static final double DEEP = 1.9;

    /**
     * One for short strips, for its pilot and whatever goes in behind: the figures of a Pilatus PC-6 Porter of the B2
     * kind. As published: how long it is, how far its wings reach and how large they are, how heavy it may be, its
     * power, and how fast it goes, stalls and is never to go. Where its wheels are, how large its tail is, its
     * propeller, its fuel, how far what is hinged to its wings turns and how high all of it stands are from memory; how
     * it is balanced and what the air makes of it are estimates.
     */
    Sheet porter() {
        final Turbine fed = new Turbine(1, 507_000, 410_000, 480);
        final Feathered propeller = new Feathered(new Fan(new Spot(0, 1.62, 3.72), new Spot(0, 0, 1), 1.28, 3, 0.66, 0,
                -1, 75, 11, 4_000), 0.7, 209);
        return new Sheet(new Weight(2_400, 1.72, 2_800, 1.75, List.of(new Lump("engine", 230, new Spot(0, 1.62, 2.8)),
                new Lump("left wing", 160, new Spot(-3.6, HIGH, 0)),
                new Lump("right wing", 160, new Spot(3.6, HIGH, 0)),
                new Lump("left tank", 150, new Spot(-1.8, HIGH, 0)),
                new Lump("right tank", 150, new Spot(1.8, HIGH, 0)),
                new Lump("tail", 90, new Spot(0, 2, -6)))), new Carried.OnWings(wings(), List.of(propeller),
                        new Airspeeds(28.5, 24.8, 38, 58, 77), new Flown(77, 1, 1, 5.5, 6, 0.3, Math.toRadians(15), Math
                                .toRadians(28)), fed, legs()), Optional.of(new Power(fed.limit(), 0, 1.35, 0)),
                                        Stream.of( body(), surfaces(), wheels()).flatMap(List::stream).toList());
    }

    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.5, 0.4, 0.75), 0.4, 0.12, 0.22, false, true), new Leg(new Spot(1.5, 0.4,
                0.75), 0.4, 0.12, 0.22, false, true), new Leg(new Spot(0, 1.17, -6.3), 0.15, 0.05, 0.12, true, false));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-4), Math.toRadians(18.5), 0.0085, -0.06);
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.009, 0);
        return List.of(new Wing(new Spot(0, HIGH, 0.1), new Spot(REACH, HIGH + 0.14, 0.1), DEEP, DEEP, Math.toRadians(
                2), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.1, 0.56, 0.28, Math.toRadians(38), 0),
                        new Hinge(Hinge.By.ROLL, 0.58, 0.97, 0.25, Math.toRadians(16), Math.toRadians(24)))),
                new Wing(new Spot(0, 1.95, -5.95), new Spot(2.55, 1.95, -5.95), 1.35, 1.2, Math.toRadians(-1), plain,
                        true, true, List.of(new Hinge(Hinge.By.PITCH, 0.06, 1, 0.42, Math.toRadians(20), Math.toRadians(
                                28)))),
                new Wing(new Spot(0, 1.7, -5.7), new Spot(0, 3.55, -6.15), 1.9, 1.05, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.05, 1, 0.45, Math.toRadians(25), Math.toRadians(25)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cabin", 1.3, 0.92, 2.42, -2.3, 1.9),
                new Block(Block.Sort.BODY, "nose", 0.9, 1.12, 2.1, 1.9, 4.02),
                new Block(Block.Sort.BODY, "hind body", 1.1, 1.1, 2.35, -5.3, -2.3), new Block(Block.Sort.BODY,
                        "tail", 0.4, 1.4, 1.88, -6.6, -5.3));
    }

    private List<Block> surfaces() {
        return List.of(new Block(Block.Sort.WING, "wing", 2 * REACH, HIGH, HIGH + 0.27, -1.33, 0.58),
                new Block(Block.Sort.WING, "tailplane", 5.1, 1.88, 2.02, -7, -5.6),
                new Block(Block.Sort.WING, "fin", 0.16, 2.2, 3.55, -7.12, -5.3));
    }

    /** Two ahead of its middle, and one far behind, higher as it flies. */
    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.62, 0, 0.35), new Spot(-1.38, 0.8, 1.15)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(1.38, 0, 0.35), new Spot(1.62, 0.8, 1.15)),
                new Block(Block.Sort.UNDER, "tail wheel", 0.12, 1.02, 1.32, -6.45, -6.15));
    }
}
