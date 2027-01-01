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

/** The sheet of an airliner with two decks from end to end, in metres, kilograms, newtons and radians. */
record TwoDecked() {

    /** How far its wings reach to either side, and how much of that is their tips. */
    private static final double REACH = 39.87;
    private static final double TIPS = 0.9;
    /** How far out and how high its engines are, where their fans, and how far those reach: the inner, then the outer.
     * */
    private static final double INNER = 14.9;
    private static final double OUTER = 25.7;
    private static final double LOW = 2.9;
    private static final double HIGH = 3.9;
    private static final double FANS = 10.8;
    private static final double HIND_FANS = 2.8;
    private static final double FAN = 1.475;
    private static final double COWL = 1.9;
    /** How wide its body is, to either side of its middle, and between what heights. */
    private static final double HALF = 3.57;
    private static final double FOOT = 2.15;
    private static final double TOP = 10.5;
    /** Its wheels: how large, how far out and where, those under its wings and those under its body, and how far apart
     * their axles are; and those under its nose. */
    private static final double WHEEL = 0.7;
    private static final double APART = 6.2;
    private static final double BEHIND = -1.2;
    private static final double NEAR = 2.5;
    private static final double HINDMOST = -3.4;
    private static final double AXLES = 1.7;
    private static final double SMALL = 0.635;
    private static final double AHEAD = 28.5;

    /**
     * One with four engines, for some 525: the figures of an Airbus A380-800, with a third of its fuel. As published:
     * how
     * long, wide and high it is, how large its wings are and how far swept, how heavy it is empty and at the most, its
     * engines' pull, their fans and how much air goes round them, that only the inner ones push back, how many legs it
     * has, how fast it cruises and how high it goes. How wide and high its body is, where its wheels and its engines
     * are,
     * how large those are, and its tail are from memory; how it is balanced and what the air makes of it are estimates,
     * set so that it flies as is known.
     */
    Sheet twoDecked() {
        final FanJet fed = new FanJet(4, 334_000, 8.6, 85_000, 2);
        return new Sheet(new Weight(390_000, 5.6, 575_000, 5.3, Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream
                .of(new Lump("inner cowl", 2_200, new Spot(side * INNER, LOW, 8.7)), new Lump("outer cowl", 2_200, new
                        Spot(side * OUTER, HIGH, 0.7)), new Lump("wing", 85_000, new Spot(side * 15, 4.8, 1.5)))),
                Stream.of(new Lump("tail", 14_000, new Spot(0, 12, -31)))).toList()),
                new Carried.OnWings(wings(), List.of(fan(-OUTER, HIGH, HIND_FANS), fan(-INNER, LOW, FANS), fan(INNER,
                        LOW, FANS), fan(OUTER, HIGH, HIND_FANS)), new Airspeeds(70.5, 56, 130, 150, 180, 0.85, List.of(
                                0.033, 0.25, 0.5, 0.75, 1.0)),
                        new Flown(180, 1, 1, 12, 10, 0.1, Math.toRadians(15), Math.toRadians(25), 1_500, 13_100), fed,
                        legs(), 2.5),
                Optional.of(new Power(fed.limit(), 0, 3.0, 0)),
                Stream.of(body(), cowls("inner ", INNER, LOW, FANS), cowls("outer ", OUTER, HIGH, HIND_FANS),
                        surfaces(), wheels()).flatMap(List::stream).toList());
    }

    private List<Block> cowls(final String which, final double out, final double high, final double along) {
        return new JetBoxes().engines(Block.Sort.WING, which, out, high, COWL, along - 4.4, along + 1.55);
    }

    private Feathered fan(final double out, final double high, final double along) {
        return new Feathered(new Fan(new Spot(out, high, along), new Spot(0, 0, 1), FAN, 24, 8, 0, -1, 6_250, 950,
                285_000), 0.7, 275);
    }

    /**
     * Two under its wings with four wheels each, which swing in under its body, and two with six under that, which
     * swing
     * on into it; and one that swings on into its nose.
     */
    private List<Leg> legs() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.main(new Spot(-APART, WHEEL, BEHIND), 3.4, 2.4).axled(-AXLES / 2, AXLES / 2),
                boxes.main(new Spot(APART, WHEEL, BEHIND), 3.4, 2.4).axled(-AXLES / 2, AXLES / 2), boxes.under(new
                        Spot(-NEAR, WHEEL, HINDMOST), 4.3, 2.6).axled(-AXLES, 0.0, AXLES), boxes.under(new Spot(NEAR,
                                WHEEL, HINDMOST), 4.3, 2.6).axled(-AXLES, 0.0, AXLES), boxes.nose(new Spot(0, SMALL,
                                        AHEAD), 3.4));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(15.5), 0.0064, -0.09, 0.77,
                Math.toRadians(10));
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0075, 0, 0.8, 0);
        // stiff as far as its outer engine, or that would come off it as it is drawn
        return List.of(new Wing(new Spot(0, 3.2, 13.3), new Spot(REACH - TIPS, 7.2, 13.3 - 25.8), 17.6, 4.1,
                Math.toRadians(1.8), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.11, 0.69, 0.3,
                        Math.toRadians(30), 0), new Hinge(Hinge.By.ROLL, 0.71, 0.96, 0.25, Math.toRadians(20),
                                Math.toRadians(25)))).spoiled(new Spoilers(0.2, 0.67, 0.55, 0.12, Math.toRadians(50)))
                        .bending(new Bends(2, 0.72, 5)),
                new Wing(new Spot(0, 7.6, -27), new Spot(15.18, 9.1, -36.4), 9.8, 3.7, Math.toRadians(-1), plain, true,
                        true, List.of(new Hinge(Hinge.By.PITCH, 0.12, 1, 0.3, Math.toRadians(22), Math.toRadians(28))),
                        Math.toRadians(6)),
                new Wing(new Spot(0, 9.2, -23.6), new Spot(0, 24.09, -34.3), 12.6, 4.7, 0, plain, false, true, List.of(
                        new Hinge(Hinge.By.YAW, 0.1, 1, 0.32, Math.toRadians(28), Math.toRadians(28)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 5, 5.7, 8.6, 26, 31),
                new Block(Block.Sort.BODY, "nose", 4.4, 2.5, 5.6, 26, 33.5),
                new Block(Block.Sort.BODY, "two decks", 2 * HALF, FOOT, TOP, -13.5, 26),
                new Block(Block.Sort.BODY, "hind body", 5.6, 3.8, TOP - 0.3, -24, -13.5),
                new Block(Block.Sort.BODY, "tail", 2.8, 6, 7.4, -36.4, -24));
    }

    /** Swept back, its wings are in four boxes to either side. */
    private List<Block> surfaces() {
        final JetBoxes boxes = new JetBoxes();
        return Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream.of(boxes.wing(side, "root", HALF, 9, 3.3, -4, 15),
                boxes.wing(side, "inner", 9, 17, 4.81, -6.7, 11.2), boxes.wing(side, "middle", 17, 28, 5.81, -11.1, 5),
                boxes.wing(side, "outer", 28, REACH, 6.3, -16.5, -3.2))), Stream.of(new Block(Block.Sort.WING,
                        "tailplane", 30.36, 7.5, 9.2, -39.2, -24.1), new Block(Block.Sort.WING, "fin", 0.8, 10.3, 24.09,
                                -37.9, -20.4))).toList();
    }

    private List<Block> wheels() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.wheels("left wheels", legs().get(0), 0.95), boxes.wheels("right wheels", legs().get(1),
                0.95), boxes.wheels("left body wheels", legs().get(2), 0.95), boxes.wheels("right body wheels", legs()
                        .get(3), 0.95), boxes.wheels("nose wheels", legs().get(4), 0.65));
    }
}
