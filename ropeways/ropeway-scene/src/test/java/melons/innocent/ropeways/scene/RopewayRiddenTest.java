package melons.innocent.ropeways.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Body;
import melons.innocent.core.moving.Riders;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.machine.Lifts;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.machine.Timetable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ropeway in the scene: its carriers where the timetable has them, a rider carried, and what a tick of it costs. */
class RopewayRiddenTest {

    private static final String LIFT = "the lift";
    private final DoubleBinaryOperator hill = (across, along) -> along * 0.25;

    private Ropeway ropeway(final Lift lift) {
        return new Ropeway(lift, new Spot(0, 0, 0), new Spot(0, 0, 40_000), hill);
    }

    @Test
    void everyCarrierHangsFromTheRopeWhereTheTimetableHasItFacingTheWayItGoes() {
        final Ropeway ropeway = ropeway(new Lifts().gondola());
        final RopewayInScene in = new RopewayInScene(LIFT, ropeway);
        Scene scene = new Scene();
        final List<Spot> everywhere = List.of(new Spot(0, 5_000, 20_000));
        final long began = System.nanoTime();
        final int ticks = 600;
        for (int tick = 1; tick <= ticks; tick++) {
            scene = in.at(scene, tick / 120.0, everywhere, 1e9);
        }
        System.out.printf("a tick of %d cabins, all in the scene: %.3f ms%n", in.carriers(), (System.nanoTime()
                - began) / 1e6 / ticks);
        assertEquals(in.carriers(), scene.things().size());
        final Timetable.Reckoned reckoned = ropeway.timetable().reckoned();
        for (final int number : new int[] {0, 3, reckoned.carriers() - 1}) {
            final Spot[] wanted = ropeway.course().at(reckoned.far(number, ticks / 120.0));
            final Frame frame = scene.frame(in.path(number));
            assertEquals(0, frame.at().minus(wanted[0]).length(), 0.5, "carrier " + number);
            // and it is where the core's own freedom to follow the course has it
            final Frame core = ropeway.course().moved(reckoned.far(number, ticks / 120.0)).with(in.begins());
            assertEquals(0, frame.outward(new Spot(30, -200, 50)).minus(core.outward(new Spot(30, -200, 50)))
                    .length(), 1.5, "as the core has it");
            assertEquals(0, frame.outward(new Spot(0, 0, 100)).minus(frame.at()).minus(wanted[1].times(100))
                    .length(), 0.5, "carrier " + number + " faces the way the rope goes");
            assertEquals(-100, frame.outward(new Spot(0, -100, 0)).minus(frame.at()).up(), 1e-6, "and hangs plumb");
        }
    }

    @Test
    void whoeverStandsInACabinAtTheFootIsCarriedUpTheHillAndIsStillOnItsFloor() {
        final Ropeway ropeway = ropeway(new Lifts().gondola());
        final RopewayInScene in = new RopewayInScene(LIFT, ropeway);
        final Riders riders = new Riders();
        final List<Spot> nobody = List.of();
        Scene scene = in.at(new Scene(), 0, List.of(ropeway.course().at(0)[0]), 3_000);
        final int about = scene.things().size();
        assertTrue(about >= 1 && about < 24, "only the cabins bunched in the lower station: " + about);
        final Path cabin = in.path(0);
        // the cabin's floor is so far under its grip; the rider is set on it, in its middle
        final double floor = ropeway.lift().carrier().floor().y();
        final Spot feet = scene.frame(cabin).outward(new Spot(0, floor, 0));
        scene = riders.stood(scene, "a rider", new Body(List.of(new Bounds(new Spot(-25, 0, -25), new Spot(25, 180,
                25))), 80), new Frame(feet), Optional.of(cabin));
        final double low = feet.up();
        double highest = low;
        for (int second = 1; second <= 150; second++) {
            final Scene before = scene;
            scene = in.at(scene, second, nobody, 3_000);
            final Spot now = scene.frame(new Path("a rider")).at();
            highest = Math.max(highest, now.up());
            assertEquals(0, now.minus(scene.frame(cabin).outward(new Spot(0, floor, 0))).length(), 1e-6,
                    "on the cabin's floor after " + second + " s");
            assertTrue(riders.carried(before, scene, "a rider").isPresent(), "and told it was carried");
        }
        // far from it all, and nothing of it in the scene, it is the very same scene
        final Scene empty = new Scene();
        assertTrue(empty == in.at(empty, 12, List.of(new Spot(90_000, 0, 0)), 3_000));
        // with nobody near any other, the one ridden is the only cabin left in the scene, and a tick is cheap
        assertEquals(2, scene.things().size());
        final long began = System.nanoTime();
        for (int tick = 0; tick < 600; tick++) {
            scene = in.at(scene, 150 + tick / 120.0, nobody, 3_000);
        }
        System.out.printf("a tick with one cabin ridden: %.3f ms%n", (System.nanoTime() - began) / 1e6 / 600);
        assertTrue(highest - low > 8_000, "carried up the hill, 80 m higher and more: " + (highest - low));
    }

    @Test
    void aCabinsDoorsAreOpenOnlyInAStationAndShutItIsClosedAllRound() {
        final Ropeway ropeway = ropeway(new Lifts().gondola());
        final RopewayInScene in = new RopewayInScene(LIFT, ropeway);
        final Scene scene = in.at(new Scene(), 40, List.of(new Spot(0, 5_000, 20_000)), 1e9);
        int open = 0;
        int shut = 0;
        for (int number = 0; number < in.carriers(); number++) {
            final Spot at = scene.frame(in.path(number)).at();
            final boolean station = at.along() < 2_600 || at.along() > 40_000 - 2_600;
            final boolean doors = scene.state(in.path(number)).isEmpty();
            assertEquals(in.open(number, 40), doors, "the scene has them as the timetable does");
            if (doors) {
                assertTrue(station, "open only in a station: " + at);
                open++;
            } else {
                shut++;
                // a spot in its doorway, a metre over its floor, is in a solid: nobody steps out there
                final double floor = ropeway.lift().carrier().floor().y();
                final Spot doorway = scene.frame(in.path(number)).outward(new Spot(93, floor + 100, 0));
                final String name = in.carrier(number);
                assertTrue(scene.solids(new melons.innocent.core.scene.Place(new melons.innocent.core.index.Bounds(
                        doorway.minus(new Spot(1, 1, 1)), doorway.plus(new Spot(1, 1, 1)))), 0).stream().anyMatch(
                                solid -> solid.thing().equals(name) && solid.parts().getLast()
                                        .startsWith("door")), "its doorway is closed: " + number);
            }
        }
        assertTrue(open >= 2 && shut >= 2, open + " open in the stations, " + shut + " shut on the line");
        // a chair has no doors: it is never in any state
        final RopewayInScene chairs = new RopewayInScene(LIFT, ropeway(new Lifts().detachableChair()));
        final Scene other = chairs.at(new Scene(), 40, List.of(new Spot(0, 5_000, 20_000)), 1e9);
        assertTrue(other.state(chairs.path(0)).isEmpty() && other.state(chairs.path(30)).isEmpty());
    }
}
