package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Spoilers;
import melons.innocent.core.vehicles.Wing;

/** The sheets of what flies on swept wings by jets, in metres, kilograms, newtons and radians. */
record JetWinged() {

    /** How far its wings reach to either side, and how much of that is their tips, turned up; how far out and how high
     * its engines are, and where their fans. */
    private static final double REACH = 17.95;
    private static final double TIPS = 0.75;
    private static final double OUT = 4.83;
    private static final double LOW = 1.72;
    private static final double FANS = 5.95;
    /** How wide its body is, to either side of its middle, and between what heights. */
    private static final double HALF = 1.88;
    private static final double FOOT = 1.32;
    private static final double TOP = 5.32;
    /** Its wheels: how large, how far out and where; and that under its nose. */
    private static final double WHEEL = 0.565;
    private static final double APART = 2.86;
    private static final double BEHIND = -1.35;
    private static final double SMALL = 0.35;
    private static final double AHEAD = 14.25;

    /**
     * One with one aisle, for some 170: the figures of a Boeing 737 MAX 8, half way through its fuel. As published: how
     * long, wide and high it is, how wide its body is, its engines' pull, their fans and how much air goes round them,
     * and how high it goes. How large and how far swept its wings are, how fast it cruises, how heavy it is empty, and
     * where its wheels and its engines are, are from memory; how it is balanced and what the air makes of it are
     * estimates, set so that it flies as fast at as much pull as is known.
     */
    Sheet singleAisle() {
        final FanJet fed = new FanJet(2, 128_000, 9, 10_000);
        return new Sheet(new Weight(65_000, 3, 82_600, 3, List.of(new Lump("left cowl", 900, new Spot(-OUT, LOW, 4.6)),
                new Lump("right cowl", 900, new Spot(OUT, LOW, 4.6)),
                new Lump("left wing", 8_500, new Spot(-5.6, 2.5, -1)),
                new Lump("right wing", 8_500, new Spot(5.6, 2.5, -1)),
                new Lump("tail", 1_900, new Spot(0, 6, -17)))),
                new Carried.OnWings(wings(), List.of(fan(-OUT), fan(OUT)), new Airspeeds(74, 61, 128, 150, 175, 0.79,
                        List.of(0.025, 0.125, 0.25, 0.375, 0.625, 0.75, 1.0)),
                        new Flown(175, 1, 1, 12, 10, 0.1, Math.toRadians(15), Math.toRadians(25), 1_500, 12_500), fed,
                                legs(), 2.5),
                Optional.of(new Power(fed.limit(), 0, 0.88, 0)),
                Stream.of(body(), engines(), surfaces(), wheels()).flatMap(List::stream).toList());
    }

    private Feathered fan(final double out) {
        return new Feathered(new Fan(new Spot(out, LOW, FANS), new Spot(0, 0, 1), 0.88, 18, 4.6, 0, -1, 2_780, 160,
                60_000), 0.7, 480);
    }

    /** Two far under it, each with two wheels, which swing in under its body; and one that swings on into its nose. */
    private List<Leg> legs() {
        return List.of(main(-1), main(1), new Leg(new Spot(0, SMALL, AHEAD), SMALL, 0.1, 0.25, true, false).folding(
                new Folds(new Spot(0, 2.05, AHEAD), new Spot(-1, 0, 0), Math.toRadians(96), 0.5)));
    }

    private Leg main(final int side) {
        return new Leg(new Spot(side * APART, WHEEL, BEHIND), WHEEL, 0.2, 0.35, false, true).folding(new Folds(new Spot(
                side * APART, 2.15, BEHIND), new Spot(0, 0, -side), Math.toRadians(88), 0.9));
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(15.5), 0.0062, -0.09, 0.785,
                Math.toRadians(10));
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0075, 0, 0.8, 0);
        return List.of(new Wing(new Spot(0, 2, 4.4), new Spot(REACH - TIPS, 3.9, 4.4 - 8.02), 5.75, 1.5,
                        Math.toRadians(1.8), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.11, 0.72, 0.3,
                                Math.toRadians(40), 0), new Hinge(Hinge.By.ROLL, 0.74, 0.97, 0.25, Math.toRadians(18),
                                        Math.toRadians(24)))).spoiled(new Spoilers(0.2, 0.7, 0.55, 0.12, Math
                                                .toRadians(50))),
                new Wing(new Spot(0, 4.75, -16.1), new Spot(7.17, 5.6, -20.24), 3.4, 1.16, Math.toRadians(-1), plain,
                        true, true, List.of(new Hinge(Hinge.By.PITCH, 0.12, 1, 0.3, Math.toRadians(22), Math.toRadians(
                                28))), Math.toRadians(6)),
                new Wing(new Spot(0, 4.9, -13.6), new Spot(0, 12.3, -18.8), 5.5, 1.7, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.1, 1, 0.32, Math.toRadians(28), Math.toRadians(28)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 3.4, 1.55, 5.1, 13.6, 16.6),
                new Block(Block.Sort.BODY, "nose", 1.9, 1.95, 3.9, 16.6, 18.3),
                new Block(Block.Sort.BODY, "body", 2 * HALF, FOOT, TOP, -6.5, 13.6),
                new Block(Block.Sort.BODY, "hind body", 3, 2.3, TOP, -13, -6.5),
                new Block(Block.Sort.BODY, "tail", 1.5, 3.4, 4.7, -20.3, -13));
    }

    private List<Block> engines() {
        return List.of(engine("left engine", -OUT), engine("right engine", OUT));
    }

    private Block engine(final String called, final double out) {
        return new Block(Block.Sort.BODY, called, new Spot(out - 1.05, LOW - 1.18, 3.4), new Spot(out + 1.05, LOW +
                1.18, 6.85));
    }

    /** Swept back, its wings are in three boxes to either side. */
    private List<Block> surfaces() {
        return List.of(wing("left wing's root", -3.7, -HALF, 2.1, -3.8, 5), wing("right wing's root", HALF, 3.7, 2.1,
                -3.8, 5), wing("left inner wing", -7, -3.7, 2.1, -3.8, 3.4), wing("right inner wing", 3.7, 7, 2.1, -3.8,
                        3.4), wing("left middle wing", -12.5, -7, 2.7, -4.6, 1.9), wing("right middle wing", 7, 12.5,
                                2.7, -4.6, 1.9), wing("left outer wing", -REACH, -12.5, 3.3, -5.4, -1),
                wing("right outer wing", 12.5, REACH, 3.3, -5.4, -1),
                new Block(Block.Sort.WING, "tailplane", 14.3, 4.7, 5.8, -21.1, -15.4),
                new Block(Block.Sort.WING, "fin", 0.5, 5.8, 12.3, -20.2, -13));
    }

    private Block wing(final String called, final double left, final double right, final double low, final double back,
                       final double front) {
        return new Block(Block.Sort.WING, called, new Spot(left, low, back), new Spot(right, low + 0.6, front));
    }

    private List<Block> wheels() {
        return List.of(wheel("left wheels", -APART), wheel("right wheels", APART), new Block(Block.Sort.UNDER,
                "nose wheels", 0.6, 0, 2 * SMALL, AHEAD - SMALL, AHEAD + SMALL));
    }

    private Block wheel(final String called, final double out) {
        return new Block(Block.Sort.UNDER, called, new Spot(out - 0.62, 0, BEHIND - WHEEL), new Spot(out + 0.62, 2
                * WHEEL, BEHIND + WHEEL));
    }
}
