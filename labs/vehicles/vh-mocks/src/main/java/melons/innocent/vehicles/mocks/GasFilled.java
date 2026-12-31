package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Gasbag;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** The sheet of what a bag of light gas holds up, in metres, kilograms, newtons and radians. */
record GasFilled() {

    /** How high the line down the middle of its bag is, how long that is, and how far it reaches from it. */
    private static final double AXIS = 10.3;
    private static final double LONG = 72;
    private static final double REACH = 7.08;
    /** Where the engines at its sides turn their propellers, and the one at its tail its own two. */
    private static final double OUT = 9;
    private static final double SIDES = 8;
    private static final double TAIL = -39.3;
    private static final double BESIDE = -36.9;
    /** Where its fins begin, from the front. */
    private static final double FINS = -28.2;

    /**
     * One for a dozen people: the figures of a Zeppelin NT. As published: how long, wide and high it is, how thick its
     * bag, what it weighs and how heavy it goes up, its engines' power, which of its propellers turn where, and how
     * fast it goes. How large its propellers and fins are and where all of it is, how high its bag is full, its fuel,
     * how it is balanced and stands, and what the air makes of it, are estimates.
     */
    Sheet airship() {
        final Piston fed = new Piston(447_000, 500);
        final Spot ahead = new Spot(0, 0, 1);
        return new Sheet(new Weight(10_600, 8.3, 10_690, 8.3, List.of()), new Carried.ByGas(new Gasbag(new Spot(0, AXIS,
                0), LONG, REACH, 10_320, 0.75), propeller(new Spot(-OUT, 9.5, SIDES), ahead, 1.35, 1), propeller(new
                        Spot(OUT, 9.5, SIDES), ahead, 1.35, -1), propeller(new Spot(0, AXIS, TAIL), ahead, 1.35, 1),
                        propeller(new Spot(0.9, AXIS, BESIDE), new Spot(1, 0, 0), 0.95, 1), Math.toRadians(90), Math
                                .toRadians(30), fins(), new Flown(34.7, 4, 1, 5, 2.5, 0.07, 0.2, 0.3), fed, legs()),
                Optional.of(new Power(fed.limit(), 0, 11.3, 0)), Stream.of(bag(), hung(), beside(-1, "left"), beside(1,
                        "right"), tail()).flatMap(List::stream).toList());
    }

    private Feathered propeller(final Spot at, final Spot faces, final double reach, final int way) {
        return new Feathered(new Fan(at, faces, reach, 3, 0.6 * reach, 0, way, 40, 8, 1_500), 0.8, 131);
    }

    /** Three, a third of the way round from each to the next. */
    private List<Wing> fins() {
        final Section plain = new Section(5.8, 0, Math.toRadians(20), 0.009, 0);
        final double far = Math.toRadians(20);
        return List.of(new Wing(new Spot(0, 13.2, -30), new Spot(0, 17.4, -30.5), 7, 5, 0, plain, false, false, List.of(
                new Hinge(Hinge.By.YAW, 0.05, 0.95, 0.3, far, far))), new Wing(new Spot(2.5, 8.85, -30), new Spot(6.15,
                        6.75, -30.5), 7, 5, 0, plain, true, false, List.of(new Hinge(Hinge.By.PITCH, 0.05, 0.95, 0.3,
                                far, far))));
    }

    /** Two wheels close together under where people sit, and one under its tail. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-0.4, 0.35, 5), 0.35, 0.12, 0.35, false, true), new Leg(new Spot(0.4, 0.35, 5),
                0.35, 0.12, 0.35, false, true), new Leg(new Spot(0, 0.35, -24), 0.35, 0.12, 0.35, true, false));
    }

    /** Its bag in lengths, each as thick as that is where it is thickest, a box and a narrower one over and under it.
     * */
    private List<Block> bag() {
        final Gasbag bag = new Gasbag(new Spot(0, AXIS, 0), LONG, REACH, 1, 1);
        final double[] ends = {-LONG / 2, FINS, -18, -8, 8, 18, -FINS, LONG / 2};
        final List<Block> all = new ArrayList<>();
        for (int k = 0; k + 1 < ends.length; k++) {
            final double from = ends[k];
            final double till = ends[k + 1];
            final double reach = bag.reach(from < 0 && till > 0 ? 0 : Math.min(Math.abs(from), Math.abs(till)));
            final double side = 0.65 * reach;
            all.add(new Block(Block.Sort.BODY, "bag " + (k + 1), 2 * reach, AXIS - side, AXIS + side, from, till));
            all.add(new Block(Block.Sort.BODY, "bag's back " + (k + 1), 1.24 * reach, AXIS + side, AXIS + reach, from,
                    till));
            all.add(new Block(Block.Sort.BODY, "bag's belly " + (k + 1), 1.24 * reach, AXIS - reach, AXIS - side, from,
                    till));
        }
        return all;
    }

    /** What people sit in, under it, and the wheels. */
    private List<Block> hung() {
        return List.of(new Block(Block.Sort.BODY, "saloon", 2.3, 0.9, 3.2, 4, 11.4), new Block(Block.Sort.CABIN,
                "cockpit", 2.3, 0.9, 3.2, 11.4, 14), wheel("left wheel", -0.4, 5), wheel("right wheel", 0.4, 5), wheel(
                        "tail wheel", 0, -24), new Block(Block.Sort.UNDER, "tail wheel's leg", 0.3, 0.7, 4.1, -24.4,
                                -23.6));
    }

    private Block wheel(final String called, final double across, final double along) {
        return new Block(Block.Sort.UNDER, called, new Spot(across - 0.12, 0, along - 0.35), new Spot(across + 0.12,
                0.7, along + 0.35));
    }

    /** An engine out at one side, and what holds it there. */
    private List<Block> beside(final int side, final String called) {
        return List.of(across(called + " engine", side, 8.6, 9.4, 9, 9.95, 4.4, 6.5), across(called +
                " engine's struts", side, 7.08, 8.6, 9.1, 9.7, 4.7, 6.2));
    }

    private Block across(final String called, final int side, final double in, final double out, final double low,
                         final double high, final double back, final double front) {
        return new Block(Block.Sort.UNDER, called, new Spot(side > 0 ? in : -out, low, back), new Spot(side > 0 ? out
                : -in, high, front));
    }

    /** Its fins as far as they stand out from it, and what is behind it. */
    private List<Block> tail() {
        return List.of(new Block(Block.Sort.WING, "upper fin", 0.5, 14.75, 17.4, -35.3, -28.3), new Block(
                Block.Sort.WING, "left fin", new Spot(-6.25, 6.65, -35.3), new Spot(-4.42, 7.9, -28.3)), new Block(
                        Block.Sort.WING, "right fin", new Spot(4.42, 6.65, -35.3), new Spot(6.25, 7.9, -28.3)), new
                                Block(Block.Sort.UNDER, "tail engine", 0.7, 9.95, 10.65, -38, -36), new Block(
                                        Block.Sort.UNDER, "tail engine's arm", 0.3, 10.1, 10.75, -39.4, -38));
    }
}
