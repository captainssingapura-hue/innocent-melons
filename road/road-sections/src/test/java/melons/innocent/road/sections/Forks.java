package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/** Forks to be tried: each shape of road there is, its branch on either side, parting and coming together. */
record Forks() {

    static final double METRE = 100;

    /**
     * A shape of road.
     *
     * @param name   what it is called
     * @param rises  how it rises where it comes in, and where it goes out
     * @param falls  how it falls to the right there and there
     * @param bends  how sharply it bends there and there, one over metres, to the right
     * @param lanes  how many lanes are together, how many the road that leads has by itself, and the branch
     * @param banked how the branch falls at the nose, to the side it is on
     */
    record Shape(String name, double[] rises, double[] falls, double[] bends, int[] lanes, double banked) {
    }

    List<Shape> shapes() {
        final double[] none = {0, 0};
        final double[] camber = {2, 2};
        final int[] shared = {3, 3, 1};
        return List.of(new Shape("level", none, none, none, shared, 0),
                new Shape("uphill", new double[] {4, 4}, camber, none, shared, 2),
                new Shape("over a crest", new double[] {4, -2}, camber, none, shared, 2),
                new Shape("through a dip", new double[] {-3, 3}, camber, none, shared, 2),
                new Shape("the branch banked", new double[] {3, 3}, camber, none, shared, 6),
                new Shape("banked the other way", new double[] {3, 3}, new double[] {4, 4}, none, shared, -2),
                new Shape("a lane handed over", new double[] {2, 1}, camber, none, new int[] {3, 2, 1}, 4),
                new Shape("two lanes off", new double[] {2, 2}, camber, none, new int[] {4, 3, 2}, 4),
                new Shape("half and half", new double[] {1, 2}, camber, none, new int[] {4, 2, 2}, 2),
                new Shape("round to the right", new double[] {3, 3}, new double[] {5, 5}, new double[] {1.0 / 600,
                    1.0 / 600}, shared, 6),
                new Shape("round to the left", new double[] {3, 3}, new double[] {-5, -5}, new double[] {-1.0 / 600,
                    -1.0 / 600}, shared, 0),
                new Shape("into a bend, over a crest", new double[] {4, -1}, new double[] {2, 5}, new double[] {0,
                    1.0 / 500}, shared, 6));
    }

    /** Every fork there is to try. */
    List<ForkSection> all() {
        final List<ForkSection> all = new ArrayList<>();
        for (final Shape shape : shapes()) {
            for (final Side side : Side.values()) {
                for (final ForkSection.Kind kind : ForkSection.Kind.values()) {
                    all.add(fork(shape, side, kind, 150));
                }
            }
        }
        return all;
    }

    /** {@code shape} as a fork so many metres long, somewhere on the map and heading some way. */
    ForkSection fork(final Shape shape, final Side side, final ForkSection.Kind kind, final double length) {
        final boolean parts = kind == ForkSection.Kind.PARTING;
        final Lanes together = new Lanes(shape.lanes()[0], 350, 50);
        final Lanes alone = new Lanes(shape.lanes()[1], 350, 50);
        final End from = new End(new Pose(123_456, -65_432, 1_234, 37), new Grade(shape.rises()[0]), new Crossfall(
                shape.falls()[0]), new Curvature(shape.bends()[0] / METRE), parts ? together : alone);
        final Run run = new Run(length * METRE, new Curvature(shape.bends()[1] / METRE), new Grade(shape.rises()[1]),
                new Crossfall(shape.falls()[1]));
        return new ForkSection(shape.name() + ", " + side + ", " + kind, kind, from, run, parts ? alone : together,
                side, new Lanes(shape.lanes()[2], 350, 50), new Crossfall(side.sign() * shape.banked()), 150);
    }
}
