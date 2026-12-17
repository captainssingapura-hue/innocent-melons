package melons.innocent.lifts.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * What a bank's lifts are, of what a building declares: whatever it states is kept, and the rest is derived from its
 * shaft and its landings. Where nothing fits, it says which of the things declared stands in the way. The figures are
 * ordinary ones, and no standard's.
 *
 * @param bank what is declared
 */
public record Deriving(Bank bank) {

    /** How thick a wall between two cars is, and how much is clear on every side of a car. */
    private static final double BETWEEN = 15;
    private static final double CLEAR = 10;
    /** The least and the most a car may be, across and deep. */
    private static final double LEAST = 110;
    private static final double MOST = 300;
    /** A doorway: as wide as is wanted, the least one may be, as high as is wanted, and how much is over one. */
    private static final double WIDE = 110;
    private static final double NARROW = 80;
    private static final double HIGH = 210;
    private static final double OVER = 30;
    /** The least there is over a doorway in its car, and how much is spared over a car's roof. */
    private static final double LINTEL = 5;
    private static final double SPARED = 5;
    /** How much a storey has over its doorway for its floor and its beam. */
    private static final double BEAM = 50;
    /** How long the whole way may take at speed, in seconds, and the slowest and the fastest. */
    private static final double WHOLE = 25;
    private static final double SLOWEST = 100;
    private static final double FASTEST = 1_000;
    private static final double GATHERS = 100;
    private static final double EASES = 120;
    /** How heavy a car is: so much whatever its size, and so much a square metre; and how much may be in it. */
    private static final double FRAME = 500;
    private static final double BUILT = 250;
    private static final double RATED = 400;
    private static final double PULL = 9.81;
    /** How much more a motor can do than it has to. */
    private static final double SPARE = 1.3;
    private static final double SQUARE = 1e4;
    private static final double METRE = 100;

    /**
     * A lift, and how far across the middle of the shaft it is.
     *
     * @param across how far
     * @param lift   the lift
     */
    public record Placed(double across, Lift lift) {
    }

    /** Each of the bank's lifts, from the left. */
    public List<Placed> lifts() {
        final int cars = bank.cars();
        final double each = (bank.shaft().wide() - BETWEEN * (cars - 1)) / cars;
        final Lift lift = lift(new Shaft(each, bank.shaft().deep(), bank.shaft().over()));
        final List<Placed> lifts = new ArrayList<>();
        for (int at = 0; at < cars; at++) {
            lifts.add(new Placed((at - (cars - 1) / 2.0) * (each + BETWEEN), lift));
        }
        return lifts;
    }

    private Lift lift(final Shaft shaft) {
        final double wide = shaft.wide() - 2 * CLEAR;
        final double deep = shaft.deep() - 2 * CLEAR;
        if (wide < LEAST || deep < LEAST) {
            throw new IllegalArgumentException(String.format("%d cars in a shaft %.0f by %.0f cm would be %.0f by %.0f"
                    + " each, and none is made smaller than %.0f: fewer cars, or a larger shaft", bank.cars(),
                    bank.shaft().wide(), bank.shaft().deep(), wide, deep, LEAST));
        }
        if (wide > MOST || deep > MOST) {
            throw new IllegalArgumentException(String.format("a car %.0f by %.0f cm, and none is made larger than %.0f:"
                    + " more cars, or a smaller shaft", wide, deep, MOST));
        }
        final double high = bank.stated().opening().map(Opening::high).orElse(Math.min(HIGH, storey() - BEAM));
        if (high < HIGH - OVER || high > storey() - BEAM) {
            throw new IllegalArgumentException(String.format("storeys %.0f cm apart leave no room for a doorway"
                    + " %.0f high", storey(), high));
        }
        final double over = shaft.over() - Car.ROOF - SPARED;
        if (over < high + LINTEL) {
            throw new IllegalArgumentException(String.format("%.0f cm over the highest landing leave no room for a car"
                    + " with a doorway %.0f high", shaft.over(), high));
        }
        final Car car = new Car(wide, deep, Math.min(high + OVER, over));
        final Doorway doorway = doorway(car, high);
        return new Lift(shaft, bank.landings(), car, doorway, opening(shaft, doorway), works(car),
                bank.stated().lining().orElseGet(() -> new Linings().of(bank.stated().use().orElse(Use.HOMES))));
    }

    /** How far apart the two nearest landings are. */
    private double storey() {
        double least = Double.POSITIVE_INFINITY;
        for (int at = 1; at < bank.landings().size(); at++) {
            least = Math.min(least, bank.landings().get(at).high() - bank.landings().get(at - 1).high());
        }
        return least;
    }

    private Doorway doorway(final Car car, final double high) {
        final double parting = Math.min(WIDE, car.wide() / 2);
        final double inside = car.wide() - 2 * Car.WALL;
        final double aside = Math.min(WIDE, inside * 2 / 3);
        final Doors doors = bank.stated().doors().orElse(parting >= NARROW ? Doors.PARTING : Doors.ONE_SIDE);
        final double most = doors == Doors.PARTING ? car.wide() / 2 : inside * 2 / 3;
        final double wide = bank.stated().opening().map(left -> Math.min(left.wide(), most))
                .orElse(doors == Doors.PARTING ? parting : aside);
        if (wide < NARROW) {
            throw new IllegalArgumentException(String.format("doors that open so, %s, leave %.0f cm to go through in a"
                    + " car %.0f wide, and %.0f is the least", doors, wide, car.wide(), NARROW));
        }
        return new Doorway(doors == Doors.PARTING ? 0 : (inside - wide) / 2, wide, high, doors);
    }

    /** A landing's opening: the hole that is left there, or as wide as the car's, where that is not said. */
    private Doorway opening(final Shaft shaft, final Doorway doorway) {
        final double wide = bank.stated().opening().map(Opening::wide).orElse(doorway.wide());
        // its leaves stay within the shaft, and leave at least as much to go through as the car's do
        final boolean held = doorway.doors() == Doors.PARTING ? shaft.wide() - wide >= doorway.wide() - 1e-6
                : doorway.middle() - wide >= -shaft.wide() / 2 && doorway.middle() + wide / 2 <= shaft.wide() / 2;
        if (!held || wide < doorway.wide() - 1e-6) {
            throw new IllegalArgumentException(String.format("a hole %.0f cm wide at each landing, before a doorway"
                    + " %.0f wide in a shaft %.0f wide", wide, doorway.wide(), shaft.wide()));
        }
        return new Doorway(doorway.middle(), wide, doorway.high(), doorway.doors());
    }

    private Works works(final Car car) {
        final double area = car.wide() * car.deep() / SQUARE;
        final double empty = FRAME + BUILT * area;
        final double rated = RATED * area;
        final double counter = empty + rated / 2;
        final double travel = bank.landings().getLast().high() - bank.landings().getFirst().high();
        final double speed = bank.stated().speed().orElse(Math.clamp(travel / WHOLE, SLOWEST, FASTEST));
        final double push = SPARE * ((empty + rated + counter) * GATHERS / METRE + PULL * rated / 2);
        return new Works(empty, rated, counter, push, speed, GATHERS, EASES);
    }
}
