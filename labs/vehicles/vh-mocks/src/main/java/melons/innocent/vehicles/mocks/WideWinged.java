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

/** The sheet of an airliner with two aisles and long wings, in metres, kilograms, newtons and radians. */
record WideWinged() {

    /** How far its wings reach to either side, and how much of that is their tips, swept back further. */
    private static final double REACH = 30.06;
    private static final double TIPS = 1.46;
    /** How far those rise as it lifts off. */
    private static final double RISES = 3;
    /** How far out and how high its engines are, where their fans, and how far those reach. */
    private static final double OUT = 9.85;
    private static final double LOW = 2.5;
    private static final double FANS = 9;
    private static final double FAN = 1.41;
    /** How wide its body is, to either side of its middle, and between what heights. */
    private static final double HALF = 2.88;
    private static final double FOOT = 1.79;
    private static final double TOP = 7.75;
    /** Its wheels: how large, how far out and where, and how far before and behind that; and those under its nose. */
    private static final double WHEEL = 0.69;
    private static final double APART = 4.9;
    private static final double BEHIND = -2.2;
    private static final double AXLES = 0.73;
    private static final double SMALL = 0.51;
    private static final double AHEAD = 23.63;

    /**
     * One with two aisles, for some 290: the figures of a Boeing 787-9, with two fifths of its fuel. As published: how
     * long, wide and high it is, how wide its body is, how far swept its wings are, how heavy it is at the most, its
     * engines' pull and their fans, how fast it cruises and how high it goes. How deep its wings are is between what
     * different pages say; where its wheels and its engines are, how large those are and how much air goes round them
     * are from memory; how it is balanced and what the air makes of it are estimates, set so that it flies as is known.
     */
    Sheet twoAisles() {
        final FanJet fed = new FanJet(2, 320_000, 9.3, 41_000);
        return new Sheet(new Weight(200_000, 4.4, 259_000, 4.3, List.of(new Lump("left cowl", 1_900, new Spot(-OUT, LOW,
                7)), new Lump("right cowl", 1_900, new Spot(OUT, LOW, 7)),
                new Lump("left wing", 34_000, new Spot(-9, 3.8, 0.5)),
                new Lump("right wing", 34_000, new Spot(9, 3.8, 0.5)),
                new Lump("tail", 5_000, new Spot(0, 9, -27)))),
                new Carried.OnWings(wings(), List.of(fan(-OUT), fan(OUT)), new Airspeeds(76, 62, 130, 155, 180, 0.85,
                        List.of(0.033, 0.167, 0.333, 0.5, 0.667, 0.833, 1.0)),
                        new Flown(180, 1, 1, 12, 10, 0.1, Math.toRadians(15), Math.toRadians(25), 1_500, 13_100), fed,
                        legs(), 2.5),
                Optional.of(new Power(fed.limit(), 0, 1.4, 0)),
                Stream.of(body(), new JetBoxes().engines(Block.Sort.BODY, "", OUT, LOW, 1.85, 5, 10.4), surfaces(),
                        wheels()).flatMap(List::stream).toList());
    }

    private Feathered fan(final double out) {
        return new Feathered(new Fan(new Spot(out, LOW, FANS), new Spot(0, 0, 1), FAN, 18, 7.4, 0, -1, 6_150, 900,
                260_000), 0.7, 275);
    }

    /** Two far under it, each with four wheels, which swing in under its body; and one that swings on into its nose. */
    private List<Leg> legs() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.main(new Spot(-APART, WHEEL, BEHIND), 2.75, 2.2).axled(-AXLES, AXLES), boxes.main(new Spot(
                APART, WHEEL, BEHIND), 2.75, 2.2).axled(-AXLES, AXLES), boxes.nose(new Spot(0, SMALL, AHEAD), 2.75));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(15.5), 0.0062, -0.09, 0.785,
                Math.toRadians(10));
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0075, 0, 0.8, 0);
        return List.of(new Wing(new Spot(0, 2.75, 9.2), new Spot(REACH - TIPS, 5.75, 9.2 - 18), 10.4, 2.3,
                Math.toRadians(1.8), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.11, 0.72, 0.3,
                        Math.toRadians(30), 0), new Hinge(Hinge.By.ROLL, 0.74, 0.95, 0.25, Math.toRadians(18),
                                Math.toRadians(24)))).spoiled(new Spoilers(0.2, 0.7, 0.55, 0.12, Math.toRadians(50)))
                        .bending(new Bends(RISES, 0.36, 8)),
                new Wing(new Spot(0, 6.2, -24.7), new Spot(9.9, 7.2, -31.6), 5.9, 2, Math.toRadians(-1), plain, true,
                        true, List.of(new Hinge(Hinge.By.PITCH, 0.12, 1, 0.3, Math.toRadians(22), Math.toRadians(28))),
                        Math.toRadians(6)),
                new Wing(new Spot(0, 7, -21.2), new Spot(0, 17.09, -29.3), 6.6, 2.2, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.1, 1, 0.32, Math.toRadians(28), Math.toRadians(28)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 4.6, 2, 7, 22.5, 28.2),
                new Block(Block.Sort.BODY, "nose", 2.4, 2.4, 5.2, 28.2, 29.5),
                new Block(Block.Sort.BODY, "wide body", 2 * HALF, FOOT, TOP, -11.5, 22.5),
                new Block(Block.Sort.BODY, "hind body", 4.6, 3.3, TOP - 0.25, -22, -11.5),
                new Block(Block.Sort.BODY, "tail", 2.2, 5.2, 6, -33.3, -22));
    }

    /** Swept back, its wings are in four boxes to either side. */
    private List<Block> surfaces() {
        final JetBoxes boxes = new JetBoxes();
        return Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream.of(boxes.wing(side, "root", HALF, 6.5, 2.7, -3, 9),
                boxes.wing(side, "inner", 6.5, 12, 3.4, -3, 5), boxes.wing(side, "middle", 12, 21, 4.2, -6.5, 1.8),
                boxes.wing(side, "outer", 21, REACH, 5.1, -10.8, -3.4))), Stream.of(new Block(Block.Sort.WING,
                        "tailplane", 19.8, 6, 7.5, -33, -23.2), new Block(Block.Sort.WING, "fin", 0.6, 7.5, 17.09, -31,
                                -19.6))).toList();
    }

    private List<Block> wheels() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.wheels("left wheels", legs().get(0), 0.92), boxes.wheels("right wheels", legs().get(1),
                0.92), boxes.wheels("nose wheels", legs().get(2), 0.45));
    }
}
