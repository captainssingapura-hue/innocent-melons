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

/** The sheet of what flies on wings with four engines, in metres, kilograms, newtons and radians. */
record FourWinged() {

    /** How high its wings are, and how far they reach to either side; and how far out its engines are. */
    private static final double HIGH = 4.55;
    private static final double REACH = 20.2;
    private static final double INNER = 4.95;
    private static final double OUTER = 10.15;
    /** How far its hold reaches to either side, and how high it is. */
    private static final double HALF = 1.95;
    private static final double FLOOR = 0.75;
    /** How large its wheels are, how wide, and how far out. */
    private static final double WHEEL = 0.71;
    private static final double OUT = 2.27;
    private static final double AHEAD = 0.05;
    private static final double BEHIND = -1.75;

    /**
     * One that carries vehicles, for rough strips: the figures of a Lockheed C-130H Hercules, half laden. As published:
     * how far its wings reach and how large they are, how heavy it is and may be, its engines and their power, its
     * propellers, and how fast it goes. How long and high its parts are, how fast it stalls and where its wheels are,
     * are from memory; how it is balanced and what the air makes of it are estimates.
     */
    Sheet freighter() {
        final Turbine fed = new Turbine(4, 3_420_000, 13_680_000, 12_000);
        return new Sheet(new Weight(55_000, 3.1, 70_300, 3.1, List.of(new Lump("left engines", 2_600, new Spot(-7.5,
                4.3, 2.4)), new Lump("right engines", 2_600, new Spot(7.5, 4.3, 2.4)), new Lump("left wing", 10_000, new
                        Spot(-7.6, HIGH, -0.6)), new Lump("right wing", 10_000, new Spot(7.6, HIGH, -0.6)), new Lump(
                                "tail", 1_900, new Spot(0, 5.6, -15)), new Lump("load", 8_000, new Spot(0, 1.8, 2)))),
                new Carried.OnWings(wings(), Stream.of(-OUTER, -INNER, INNER, OUTER).map(this::propeller).toList(), new
                        Airspeeds(63, 51, 90, 146, 164), new Flown(164, 1, 1, 9, 8, 0.15, Math.toRadians(15), Math
                                .toRadians(28)), fed, legs(), 2.5), Optional.of(new Power(fed.limit(), 0, 2.7, 0)),
                Stream.of(body(), engines(), surfaces(), wheels()).flatMap(List::stream).toList());
    }

    private Feathered propeller(final double out) {
        return new Feathered(new Fan(new Spot(out, 4.35, 4.6), new Spot(0, 0, 1), 2.055, 4, 2.1, 0, -1, 500, 420,
                60_000), 0.7, 106.8);
    }

    /** Two under either side of its hold, one behind the other, and one under its nose, which the pedals steer. */
    private List<Leg> legs() {
        return List.of(main(-OUT, AHEAD), main(OUT, AHEAD), main(-OUT, BEHIND), main(OUT, BEHIND), new Leg(new Spot(0,
                0.5, 9.1), 0.5, 0.12, 0.28, true, false));
    }

    private Leg main(final double out, final double along) {
        return new Leg(new Spot(out, WHEEL, along), WHEEL, 0.16, 0.34, false, true);
    }

    private List<Wing> wings() {
        final Section wing = new Section(6.1, Math.toRadians(-2.6), Math.toRadians(20.5), 0.0075, -0.06);
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.0085, 0);
        return List.of(new Wing(new Spot(0, HIGH + 0.2, 0), new Spot(REACH, HIGH + 0.7, -0.3), 5.3, 2.7,
                        Math.toRadians(1.5), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.1, 0.68, 0.36,
                                Math.toRadians(38), 0), new Hinge(Hinge.By.ROLL, 0.7, 0.98, 0.26, Math.toRadians(15),
                                        Math.toRadians(25)))),
                new Wing(new Spot(0, 5.65, -14.6), new Spot(8.05, 5.65, -15), 4.1, 2.2, Math.toRadians(0.5), plain,
                        true, true, List.of(new Hinge(Hinge.By.PITCH, 0.08, 1, 0.38, Math.toRadians(20), Math.toRadians(
                                32)))),
                new Wing(new Spot(0, 5, -13.6), new Spot(0, 11.5, -15.6), 5.6, 2.4, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.08, 1, 0.36, Math.toRadians(30), Math.toRadians(30)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "flight deck", 3.5, 2.5, 4.8, 7.6, 10.4),
                new Block(Block.Sort.BODY, "chin", 3.5, 0.9, 2.5, 7.6, 10.4),
                new Block(Block.Sort.BODY, "nose", 2.6, 1, 3.1, 10.4, 11.5),
                new Block(Block.Sort.BODY, "hold", 2 * HALF, FLOOR, HIGH, -6.4, 7.6),
                new Block(Block.Sort.BODY, "tail", 2.6, 2.7, HIGH, -18.1, -6.4),
                new Block(Block.Sort.BODY, "left wheels' cover", new Spot(-2.75, 1.42, -3.8), new Spot(-HALF, 2.3,
                        2.2)),
                new Block(Block.Sort.BODY, "right wheels' cover", new Spot(HALF, 1.42, -3.8), new Spot(2.75, 2.3,
                        2.2)));
    }

    private List<Block> engines() {
        return List.of(engine("left outer engine", -OUTER), engine("left inner engine", -INNER), engine(
                "right inner engine", INNER), engine("right outer engine", OUTER));
    }

    private Block engine(final String called, final double out) {
        return new Block(Block.Sort.BODY, called, new Spot(out - 0.6, 3.6, -1.4), new Spot(out + 0.6, HIGH, 4.4));
    }

    private List<Block> surfaces() {
        return List.of(new Block(Block.Sort.WING, "wing", 2 * REACH, HIGH, HIGH + 0.9, -4, 1.35),
                new Block(Block.Sort.WING, "fin's foot", 0.5, HIGH, 5.45, -17.9, -12.2),
                new Block(Block.Sort.WING, "tailplane", 16.1, 5.45, 5.9, -17.7, -13.5),
                new Block(Block.Sort.WING, "fin", 0.5, 5.9, 11.5, -17.9, -12.4));
    }

    private List<Block> wheels() {
        return List.of(wheel("left front wheel", -OUT, AHEAD), wheel("right front wheel", OUT, AHEAD), wheel(
                "left hind wheel", -OUT, BEHIND), wheel("right hind wheel", OUT, BEHIND), new Block(Block.Sort.UNDER,
                        "nose wheel", 0.6, 0, 0.9, 8.6, 9.6));
    }

    private Block wheel(final String called, final double out, final double along) {
        return new Block(Block.Sort.UNDER, called, new Spot(out - 0.26, 0, along - WHEEL), new Spot(out + 0.26, 2
                * WHEEL, along + WHEEL));
    }
}
