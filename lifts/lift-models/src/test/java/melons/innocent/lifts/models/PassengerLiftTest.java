package melons.innocent.lifts.models;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Pose;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The passenger lift built at several sizes and put in many poses, with nothing that moves it. */
class PassengerLiftTest {

    private final List<Shaft> shafts = List.of(new Shaft(280, 230), new Shaft(172.5, 210), new Shaft(320, 320),
            new Shaft(150, 140));

    private Lift lift(final Shaft shaft) {
        return new Deriving(new Bank(shaft, IntStream.range(0, 5).mapToObj(at -> new Landing(String.valueOf(at + 1),
                20 + at * 320)).toList(), 1, new Stated())).lifts().getFirst().lift();
    }

    /** Every solid of {@code whole}, as the box it is in the world. */
    private void solids(final Umbrella whole, final Frame frame, final String name, final Map<String, Bounds> all) {
        if (whole.form().isPresent()) {
            all.put(name, frame.outward(whole.bounds()));
        }
        whole.parts(whole.bounds()).forEach(part -> solids(whole.part(part).umbrella(),
                frame.with(whole.part(part).stands()), name + "/" + part, all));
    }

    private boolean into(final Bounds one, final Bounds other) {
        final Spot low = one.least().minus(other.most());
        final Spot high = other.least().minus(one.most());
        return Math.max(Math.max(Math.max(low.across(), high.across()), Math.max(low.up(), high.up())),
                Math.max(low.along(), high.along())) < -1e-6;
    }

    @Test
    void inAnyPoseItHoldsToTheLawsAndNoPartOfItIsInAnother() {
        for (final Shaft shaft : shafts) {
            final PassengerLift model = new PassengerLift(lift(shaft));
            for (final Pose pose : List.of(model.posed(0, 0, OptionalInt.of(0)), model.posed(0, 1, OptionalInt.of(0)),
                    model.posed(640, 0.4, OptionalInt.of(2)), model.posed(777, 0, OptionalInt.empty()),
                    model.posed(1_280, 1, OptionalInt.of(4)))) {
                final Umbrella is = model.made().as(pose);
                assertEquals(List.of(), new Laws(is, 60).problems(), shaft + " " + pose);
                final Map<String, Bounds> solids = new TreeMap<>();
                solids(is, new Frame(), "", solids);
                solids.forEach((name, box) -> {
                    assertTrue(Math.abs(box.middle().across()) <= shaft.wide() / 2
                            && box.most().across() <= shaft.wide() / 2 + 1e-6
                            && box.least().across() >= -shaft.wide() / 2 - 1e-6
                            && box.most().along() <= shaft.deep() / 2 + 1e-6, name + " is in its shaft: " + box);
                    solids.forEach((other, its) -> assertTrue(name.equals(other) || !into(box, its),
                            name + " and " + other + " in " + pose + " of " + shaft));
                });
            }
        }
    }

    @Test
    void itKnowsWhoIsInTheCarAndWhoIsBeforeWhichDoors() {
        final PassengerLift model = new PassengerLift(lift(new Shaft(280, 230)));
        assertTrue(model.within(new Spot(0, 780, 0), 640) && !model.within(new Spot(0, 780, 0), 0));
        assertEquals(OptionalInt.of(2), model.before(new Spot(30, 780, 180)));
        assertEquals(OptionalInt.empty(), model.before(new Spot(30, 780, 0)));
        assertEquals(OptionalInt.empty(), model.before(new Spot(30, 930, 180)));
    }
}
