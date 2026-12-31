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

/** The sheet of an airliner with four engines and a hump, in metres, kilograms, newtons and radians. */
record Humped() {

    /** How far its wings reach to either side, and how much of that is their tips, swept back further. */
    private static final double REACH = 34.2;
    private static final double TIPS = 1.9;
    /** How far out and how high its engines are, where their fans, and how far those reach: the inner, then the outer.
     * */
    private static final double INNER = 11.68;
    private static final double OUTER = 20.83;
    private static final double LOW = 2.7;
    private static final double HIGH = 3.7;
    private static final double FANS = 10.3;
    private static final double HIND_FANS = 2.6;
    private static final double FAN = 1.33;
    /** How wide its body is, to either side of its middle, and between what heights, but for its hump. */
    private static final double HALF = 3.25;
    private static final double FOOT = 2;
    private static final double TOP = 8.5;
    /** Its wheels: how large, how far out and where, those under its wings and those under its body, and how far before
     * and behind that; and those under its nose. */
    private static final double WHEEL = 0.67;
    private static final double APART = 5.5;
    private static final double BEHIND = -0.9;
    private static final double NEAR = 1.92;
    private static final double HINDMOST = -3.97;
    private static final double AXLES = 0.74;
    private static final double SMALL = 0.62;
    private static final double AHEAD = 27.2;

    /**
     * One with four engines, for some 410: the figures of a Boeing 747-8, with two fifths of its fuel. As published:
     * how
     * long, wide and high it is, how wide its body is, how large its wings are, how heavy it is empty and at the most,
     * its
     * engines' pull, their fans and how much air goes round them, how fast it cruises and how high it goes. How far
     * swept
     * its wings are is what its forerunners' were. Where its wheels and its engines are, how large those are, its hump
     * and its tail are from memory; how it is balanced and what the air makes of it are estimates, set so that it flies
     * as is known.
     */
    Sheet humped() {
        final FanJet fed = new FanJet(4, 296_000, 8, 76_000);
        return new Sheet(new Weight(320_000, 5.2, 447_700, 5, Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream.of(
                new Lump("inner cowl", 1_700, new Spot(side * INNER, LOW, 8.3)), new Lump("outer cowl", 1_700, new Spot(
                        side * OUTER, HIGH, 0.6)), new Lump("wing", 60_000, new Spot(side * 13.5, 4.6, 1.9)))), Stream
                                .of(new Lump("tail", 10_000, new Spot(0, 11, -33)))).toList()),
                new Carried.OnWings(wings(), List.of(fan(-OUTER, HIGH, HIND_FANS), fan(-INNER, LOW, FANS), fan(INNER,
                        LOW, FANS), fan(OUTER, HIGH, HIND_FANS)), new Airspeeds(79, 63, 138, 158, 185, 0.855, List.of(
                                0.033, 0.167, 0.333, 0.667, 0.833, 1.0)),
                        new Flown(185, 1, 1, 12, 10, 0.1, Math.toRadians(15), Math.toRadians(25), 1_500, 13_100), fed,
                        legs(), 2.5),
                Optional.of(new Power(fed.limit(), 0, 2.0, 0)),
                Stream.of(body(), new JetBoxes().engines(Block.Sort.WING, "inner ", INNER, LOW, 1.75, 6.2, 11.8), new
                        JetBoxes().engines(Block.Sort.WING, "outer ", OUTER, HIGH, 1.75, -1.5, 4.1), surfaces(),
                                wheels()).flatMap(List::stream).toList());
    }

    private Feathered fan(final double out, final double high, final double along) {
        return new Feathered(new Fan(new Spot(out, high, along), new Spot(0, 0, 1), FAN, 18, 7, 0, -1, 5_610, 730,
                227_000), 0.7, 290);
    }

    /**
     * Two under its wings, which swing in under its body, and two under that, a little behind them, which swing on into
     * it, each with four wheels; and one that swings on into its nose. Those under its body are turned against that one
     * in a sharp bend.
     */
    private List<Leg> legs() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.main(new Spot(-APART, WHEEL, BEHIND), 3, 2.2).axled(-AXLES, AXLES), boxes.main(new Spot(
                APART, WHEEL, BEHIND), 3, 2.2).axled(-AXLES, AXLES), boxes.under(new Spot(-NEAR, WHEEL, HINDMOST), 4,
                        1.8).axled(-AXLES, AXLES).countering(0.37), boxes.under(new Spot(NEAR, WHEEL, HINDMOST), 4, 1.8)
                                .axled(-AXLES, AXLES).countering(0.37), boxes.nose(new Spot(0, SMALL, AHEAD), 3.1));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(15.5), 0.0064, -0.09, 0.735,
                Math.toRadians(10));
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0075, 0, 0.8, 0);
        // stiff as far as its outer engine, or that would come off it as it is drawn
        return List.of(new Wing(new Spot(0, 3, 12.7), new Spot(REACH - TIPS, 7, 12.7 - 24.8), 13.8, 3.3,
                Math.toRadians(1.8), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.11, 0.72, 0.3,
                        Math.toRadians(30), 0), new Hinge(Hinge.By.ROLL, 0.74, 0.95, 0.25, Math.toRadians(18),
                                Math.toRadians(24)))).spoiled(new Spoilers(0.2, 0.7, 0.55, 0.12, Math.toRadians(50)))
                        .bending(new Bends(1.5, 0.66, 5)),
                new Wing(new Spot(0, 7.5, -29.3), new Spot(11.08, 8.9, -37.8), 9.2, 3, Math.toRadians(-1), plain, true,
                        true, List.of(new Hinge(Hinge.By.PITCH, 0.12, 1, 0.3, Math.toRadians(22), Math.toRadians(28))),
                        Math.toRadians(6)),
                new Wing(new Spot(0, 8.4, -25.6), new Spot(0, 19.35, -35.8), 11.2, 4.1, 0, plain, false, true, List.of(
                        new Hinge(Hinge.By.YAW, 0.1, 1, 0.32, Math.toRadians(28), Math.toRadians(28)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 4.6, 6.9, 10, 26, 31.2),
                new Block(Block.Sort.BODY, "nose", 3.6, 2.8, 6.6, 26, 34.9),
                new Block(Block.Sort.BODY, "hump", 5.2, TOP, 10.25, 2, 26),
                new Block(Block.Sort.BODY, "main body", 2 * HALF, FOOT, TOP, -14.5, 26),
                new Block(Block.Sort.BODY, "hind body", 5.2, 3.8, TOP - 0.1, -27, -14.5),
                new Block(Block.Sort.BODY, "tail", 2.6, 5.9, 7.2, -39.5, -27));
    }

    /** Swept back, its wings are in four boxes to either side. */
    private List<Block> surfaces() {
        final JetBoxes boxes = new JetBoxes();
        return Stream.concat(Stream.of(-1, 1).flatMap(side -> Stream.of(boxes.wing(side, "root", HALF, 8, 3, -4, 13),
                boxes.wing(side, "inner", 8, 14, 4.46, -5, 9.4), boxes.wing(side, "middle", 14, 22, 5.46, -9.2, 4.3),
                boxes.wing(side, "outer", 22, REACH, 5.7, -16.6, -2.5))), Stream.of(new Block(Block.Sort.WING,
                        "tailplane", 22.17, 7.3, 9.2, -40, -27), new Block(Block.Sort.WING, "fin", 0.7, 9.2, 19.35,
                                -38.9, -22.8))).toList();
    }

    private List<Block> wheels() {
        final JetBoxes boxes = new JetBoxes();
        return List.of(boxes.wheels("left wheels", legs().get(0), 0.9), boxes.wheels("right wheels", legs().get(1),
                0.9), boxes.wheels("left body wheels", legs().get(2), 0.9), boxes.wheels("right body wheels", legs()
                        .get(3), 0.9), boxes.wheels("nose wheels", legs().get(4), 0.6));
    }
}
