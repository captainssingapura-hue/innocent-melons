package melons.innocent.lifts.models;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Jointed;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Car;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Doors;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Opening;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The lift's side of what a well promises: whatever well it is put in, in no pose does any of it leave its own shaft,
 * from its car's floor at the lowest landing to what is over the highest; and wide open, its doors leave the way
 * through clear. A building keeps that shaft empty, so no building need be tried with a lift in it.
 */
class WithinItsShaftTest {

    private static final double SAME = 1e-6;

    @Test
    void whateverTheWellNoneOfItLeavesItsShaft() {
        final Random chance = new Random(81);
        int lifts = 0;
        for (int well = 0; well < 4_000; well++) {
            final double storey = 280 + chance.nextInt(300);
            final double high = 180 + chance.nextInt(80);
            final Shaft shaft = new Shaft(130 + chance.nextInt(900), 130 + chance.nextInt(220),
                    200 + chance.nextInt(200));
            final Stated stated = new Stated(chance.nextInt(3) == 0 ? Optional.of(Doors.values()[chance.nextInt(2)])
                    : Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), chance.nextBoolean()
                    ? Optional.of(new Opening(80 + chance.nextInt(60), high)) : Optional.empty());
            final List<Deriving.Placed> placed;
            try {
                placed = new Deriving(new Bank(shaft, IntStream.range(0, 2 + chance.nextInt(5)).mapToObj(at ->
                        new Landing(String.valueOf(at), at * storey)).toList(), 1 + chance.nextInt(4), stated)).lifts();
            } catch (final IllegalArgumentException refused) {
                continue;
            }
            lifts++;
            held(placed.getFirst().lift());
        }
        assertTrue(lifts > 500, "wells that can have lifts: " + lifts);
    }

    private void held(final Lift lift) {
        final PassengerLift model = new PassengerLift(lift);
        final Jointed made = model.made();
        // its bounds take in every pose that there is
        final Bounds all = made.bounds();
        final double wide = lift.shaft().wide() / 2 + SAME;
        final double deep = lift.shaft().deep() / 2 + SAME;
        assertTrue(all.least().across() >= -wide && all.most().across() <= wide && all.least().along() >= -deep
                && all.most().along() <= deep, all + " of " + lift.shaft());
        final double top = lift.landings().getLast().high();
        assertTrue(all.least().up() >= lift.landings().getFirst().high() - Car.FLOOR - SAME
                && all.most().up() <= top + lift.shaft().over() - SAME, all + " under " + (top + lift.shaft().over()));
        // and wide open at a landing, nothing is in the way through, as wide and as high as the car's doorway is
        final double half = lift.doorway().wide() / 2;
        final Bounds way = new Bounds(new Spot(lift.doorway().middle() - half + 0.01, top + 1, deep - 30),
                new Spot(lift.doorway().middle() + half - 0.01, top + lift.doorway().high() - 1, deep));
        final Jointed open = (Jointed) made.as(model.posed(lift.travel(), 1,
                OptionalInt.of(lift.landings().size() - 1)));
        open.parts(way).stream().filter(name -> !name.equals(PassengerLift.CAR)).forEach(name -> assertTrue(
                !open.part(name).round().overlaps(way), name + " is in the way through"));
        final Jointed car = (Jointed) open.part(PassengerLift.CAR).umbrella();
        final Bounds in = new Bounds(way.least().minus(new Spot(0, top, 0)), way.most().minus(new Spot(0, top, 0)));
        car.parts(in).forEach(name -> assertTrue(!car.part(name).round().overlaps(in), "the car's " + name));
    }
}
