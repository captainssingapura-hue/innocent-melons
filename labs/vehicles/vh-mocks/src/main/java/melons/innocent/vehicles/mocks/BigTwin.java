package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Bends;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Spoilers;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** The sheet of the largest airliner with two engines, in metres, kilograms, newtons and radians. */
record BigTwin() {

    /** How far its wings reach to either side, and how much of that is their tips, swept back further. */
    private static final double REACH = 32.4;
    private static final double TIPS = 1.95;
    /** How far those rise as it lifts off. */
    private static final double RISES = 2;
    /** How far out and how high its engines are, where their fans, and how far those reach. */
    private static final double OUT = 9.61;
    private static final double LOW = 3;
    private static final double FANS = 11.2;
    private static final double FAN = 1.64;
    /** How wide its body is, to either side of its middle, and between what heights. */
    private static final double HALF = 3.1;
    private static final double FOOT = 2.1;
    private static final double TOP = 8.3;
    /** Its wheels: how large, how far out and where, and how far before and behind that; and those under its nose. */
    private static final double WHEEL = 0.67;
    private static final double APART = 5.49;
    private static final double BEHIND = -2.5;
    private static final double AXLES = 1.45;
    private static final double SMALL = 0.54;
    private static final double AHEAD = 28.72;

    /**
     * One with two aisles, for some 390: the figures of a Boeing 777-300ER, with two sevenths of its fuel. As
     * published:
     * how long, wide and high it is, how wide its body is, how large and how far swept its wings are, how heavy it is
     * empty and at the most, its engines' pull, their fans and how much air goes round them, how fast it cruises and
     * how
     * high it goes. Where its wheels and its engines are, how large those are and its tail are from memory; how it is
     * balanced and what the air makes of it are estimates, set so that it flies as is known.
     */
    Sheet bigTwin() {
        final FanJet fed = new FanJet(2, 513_000, 9, 42_000);
        return new Sheet(new Weight(250_000, 4.8, 351_500, 4.6, List.of(new Lump("left cowl", 2_900, new Spot(-OUT, LOW,
                9)), new Lump("right cowl", 2_900, new Spot(OUT, LOW, 9)),
                new Lump("left wing", 43_000, new Spot(-9.5, 4.1, 0.8)),
                new Lump("right wing", 43_000, new Spot(9.5, 4.1, 0.8)),
                new Lump("tail", 7_000, new Spot(0, 10, -32.5)))),
                new Carried.OnWings(wings(), List.of(fan(-OUT), fan(OUT)), new Airspeeds(79, 64, 135, 155, 180, 0.84,
                        List.of(0.033, 0.167, 0.5, 0.667, 0.833, 1.0)),
                        new Flown(180, 1, 1, 12, 10, 0.1, Math.toRadians(15), Math.toRadians(25), 1_500, 13_100), fed,
                        legs(), 2.5),
                Optional.of(new Power(fed.limit(), 0, 1.9, 0)),
                Stream.of(body(), new JetBoxes().engines(Block.Sort.BODY, "", OUT, LOW, 2.1, 6.3, 12.9), surfaces(),
                        wheels()).flatMap( List::stream).toList());
    }

    private Feathered fan(final double out) {
        return new Feathered(new Fan(new Spot(out, LOW, FANS), new Spot(0, 0, 1), FAN, 22, 8.6, 0, -1, 8_760, 1_730,
                485_000), 0.7, 236);
    }

    /** Two far under it, each with six wheels, which swing in under its body; and one that swings on into its nose. */
    private List<Leg> legs() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.main(new Spot(-APART, WHEEL, BEHIND), 2.95, 3.2).axled(-AXLES, 0.0, AXLES), boxes.main(
                new Spot(APART, WHEEL, BEHIND), 2.95, 3.2).axled(-AXLES, 0.0, AXLES), boxes.nose(new Spot(0, SMALL,
                        AHEAD), 3));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(15.5), 0.0064, -0.09, 0.78,
                Math.toRadians(10));
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0075, 0, 0.8, 0);
        return List.of(new Wing(new Spot(0, 3.05, 10.1), new Spot(REACH - TIPS, 6.2, 10.1 - 18.73), 11.6, 2.4,
                Math.toRadians(1.8), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.11, 0.72, 0.3,
                        Math.toRadians(30), 0), new Hinge(Hinge.By.ROLL, 0.74, 0.95, 0.25, Math.toRadians(18),
                                Math.toRadians(24)))).spoiled(new Spoilers(0.2, 0.7, 0.55, 0.12, Math.toRadians(50)))
                        .bending(new Bends(RISES, 0.36, 8)),
                new Wing(new Spot(0, 6.8, -29.2), new Spot(10.76, 7.9, -36.6), 7, 2.35, Math.toRadians(-1), plain, true,
                        true, List.of(new Hinge(Hinge.By.PITCH, 0.12, 1, 0.3, Math.toRadians(22), Math.toRadians(28))),
                        Math.toRadians(6)),
                new Wing(new Spot(0, 7.6, -25.6), new Spot(0, 18.85, -35), 8, 2.8, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.1, 1, 0.32, Math.toRadians(28), Math.toRadians(28)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 4.9, 2.4, 7.5, 27.6, 33.3),
                new Block(Block.Sort.BODY, "nose", 2.6, 2.8, 5.7, 33.3, 34.6),
                new Block(Block.Sort.BODY, "long body", 2 * HALF, FOOT, TOP, -15, 27.6),
                new Block(Block.Sort.BODY, "hind body", 5, 3.6, TOP - 0.25, -27, -15),
                new Block(Block.Sort.BODY, "tail", 2.4, 5.6, 6.5, -39.26, -27));
    }

    /** Swept back, its wings are in four boxes to either side. */
    private List<Block> surfaces() {
        final JetBoxes boxes = new JetBoxes();
        return Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream.of(boxes.wing(side, "root", HALF, 7, 3, -4, 10),
                boxes.wing(side, "inner", 7, 13, 3.8, -3.4, 5.8), boxes.wing(side, "middle", 13, 22.5, 4.6, -7.2, 2.6),
                boxes.wing(side, "outer", 22.5, REACH, 5.6, -12.4, -3))), Stream.of(new Block(Block.Sort.WING,
                        "tailplane", 21.52, 6.6, 8.2, -38.5, -27.4), new Block(Block.Sort.WING, "fin", 0.6, 8.2, 18.85,
                                -37.2, -23.6))).toList();
    }

    private List<Block> wheels() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.wheels("left wheels", legs().get(0), 0.97), boxes.wheels("right wheels", legs().get(1),
                0.97), boxes.wheels("nose wheels", legs().get(2), 0.52));
    }
}
