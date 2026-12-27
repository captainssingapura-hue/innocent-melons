package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Going;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.TruckTurning;
import melons.innocent.parts.core.Group;
import melons.innocent.rack.loads.OnPosts;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Stationary;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Heights;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The road tractor on the heavy rack: how it stands and carries a trailer, how it runs there, and that all fits. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TruckOnRackTest {

    private static final double STEP = 1.0 / 120;
    /** What of a trailer it carries where both are as heavy as the law lets them. */
    private static final double LADEN = 12_600;
    private static final Weighed.Cargo NONE = new Weighed.Cargo(0, 0, 0);

    private final RackFigures rack = RackSize.HEAVY.figures();
    private final TruckOnRack truck = new TruckOnRack(new TruckChassis().made());
    private final StoodOn on = new StoodOn(truck, rack);

    private Resting free(final double pressed, final Heights heights) {
        return new OnPosts(truck.weighed().with(truck.laden(pressed))).free(heights);
    }

    @Test
    void standsAsItIsDrawnAndInEveryWay() {
        final Resting level = free(0, new Heights(3));
        assertEquals(0, level.up(), 0.02);
        assertEquals(0, level.pitch(), 0.01);
        assertEquals(List.of(2_300L, 900L, 900L), level.left().stream().map(w -> Math.round(w.load())).toList());
        for (final Stationary way : Stationary.values()) {
            for (final double by : new double[] {10, 20}) {
                for (final double pressed : new double[] {0, LADEN}) {
                    final Weighed all = truck.weighed().with(truck.laden(pressed));
                    final Resting rests = new OnPosts(all).free(way.heights(3, by));
                    assertEquals(all.kilograms(), rests.posts(), 0.1, way.title());
                    final Resting held = new OnPosts(all).held(way.heights(3, by));
                    assertEquals(all.kilograms(), held.posts() + held.stands(), 0.1, way.title());
                }
            }
        }
    }

    /** Its coupling loaded: air let in, so it rides as high as before; both driven axles carrying alike. */
    @Test
    void aTrailerOnItAndItRidesAsHighAsEmpty() {
        final Resting laden = free(LADEN, new Heights(3));
        System.out.printf(Locale.ROOT, "laden: front %.0f kg, driven %.0f and %.0f; %.1f cm up in front, driven axles"
                + " %.2f and %.2f up; %.1f bar, empty %.1f%n", 2 * laden.left().get(0).load(), 2 * laden.left().get(1)
                .load(), 2 * laden.left().get(2).load(), laden.left().get(0).travel(), laden.left().get(1).travel(),
                laden.left().get(2).travel(), truck.bar(laden), truck.bar(free(0, new Heights(3))));
        assertEquals(laden.left().get(1).load(), laden.left().get(2).load(), 60);
        assertTrue(Math.abs(laden.left().get(1).travel()) < 1.5, "held up by its valve");
        assertTrue(2 * laden.left().get(0).load() < 5_670, "within what its front axle is made for");
        assertTrue(4 * laden.left().get(1).load() < 18_144, "and its driven ones");
        assertTrue(truck.bar(laden) > 4 && truck.bar(laden) < 7);
    }

    /** One axle's posts let up: the air goes to and fro between them, and both still carry alike, within its travel. */
    @Test
    void oneDrivenAxleOverABump() {
        final Resting bump = free(LADEN, new Heights(3).both(2, 5));
        assertEquals(bump.left().get(1).load(), bump.left().get(2).load(), 0.03 * bump.left().get(2).load());
        assertTrue(bump.left().get(2).travel() > 3, "the second up " + bump.left().get(2).travel());
    }

    /** Every tyre on its belt or over it, both of a pair together. */
    @Test
    void everyTyreOnItsPanOrOverIt() {
        final Heights heights = Stationary.CROSSED.heights(3, 10);
        final StoodOn.Found found = on.found(new StoodOn.Tried(heights, false, truck.laden(LADEN)));
        final List<String> tyres = truck.assembled().placed().keySet().stream().filter(p -> p.part().group()
                == Group.TYRES).map(p -> p.said()).toList();
        assertEquals(10, tyres.size());
        for (final String name : tyres) {
            final int axle = name.contains("front") ? 0 : name.contains("first") ? 1 : 2;
            final boolean left = name.startsWith("left");
            final double post = (left ? heights.left() : heights.right()).get(axle);
            final Posture.Placed tyre = found.posture().parts().get(name);
            final double low = tyre.form().orElseThrow().points().stream().map(tyre.moved()::of).mapToDouble(Vec3::y)
                    .min().orElseThrow() - rack.ground() - post;
            final double load = (left ? found.resting().left() : found.resting().right()).get(axle).load();
            assertTrue(low > -1e-6 && low < (load > 0 ? 2 : 15), name + " " + low + " over its belt");
        }
    }

    /** Started, driven off with a trailer: its engine, its shafts and its wheels as its gears have them. */
    @Test
    void drivenOnTheBeltsAndHeldBackByItsEngine() {
        final StoodOn.Found found = on.found(new StoodOn.Tried(new Heights(3), false, truck.laden(LADEN)));
        final OnBelts belts = new OnBelts(truck, rack);
        assertEquals(8_200 + LADEN / 0.45, belts.road(found.resting(), truck.laden(LADEN), Axles.REAR).mass(), 1);
        final Moment idling = driven(belts, found, truck.works().parked(), new Driver(true, 0, 1, Lever.N, 0,
                Axles.REAR), 3);
        Moment now = driven(belts, found, idling, new Driver(true, 0.9, 0, Lever.D, 0, Axles.REAR), 30);
        final Going going = now.going();
        assertTrue(going.kmh() > 40 && going.kmh() < 90, going.toString());
        now = driven(belts, found, now, new Driver(true, 0.3, 0, Lever.D, 0, Axles.REAR), 4);
        final Map<String, Double> speeds = belts.speeds(now.going(), found.resting());
        final double wheel = speeds.get("right second rear wheel");
        assertEquals(2.41, speeds.get(TruckTurning.SHAFT) / wheel, 0.01);
        assertEquals(wheel, speeds.get("left front wheel"), 1e-9);
        assertEquals(now.going().engine().revs(), speeds.get(TruckTurning.CRANK), 1e-9);
        final Moment held = driven(belts, found, now, new Driver(true, 0, 0, Lever.D, 0, Axles.REAR, 1), 8);
        final Moment coasting = driven(belts, found, now, new Driver(true, 0, 0, Lever.D, 0, Axles.REAR), 8);
        assertTrue(held.going().speed() < coasting.going().speed() - 0.5, held.going() + " and " + coasting.going());
        assertEquals(1, driven(belts, found, now, new Driver(true, 0, 0, Lever.D, 0, Axles.REAR, 1), 2).braking(), 1e-9);
    }

    private Moment driven(final OnBelts belts, final StoodOn.Found found, final Moment from, final Driver driver,
                          final double seconds) {
        Moment now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = truck.works().stepped(now, driver, belts.road(found.resting(), truck.laden(LADEN), Axles.REAR),
                    STEP);
        }
        return now;
    }

    /** What turns is there, where the axles have let it to; found quickly enough for each frame. */
    @Test
    void turnedWhereItsWheelsHaveGot() {
        final StoodOn.Found found = on.found(new StoodOn.Tried(new Heights(3).left(0, 10).right(1, -8), false, NONE));
        final Spun spun = new Spun(truck, on, rack);
        final List<String> names = on.assembled().placed().keySet().stream().map(p -> p.said()).toList();
        spun.spinning().forEach(s -> assertTrue(names.contains(s.part()), s.part()));
        final Posture still = spun.turned(found, new Turns());
        still.parts().forEach((name, placed) -> {
            if (placed.form().isEmpty()) {
                final Vec3 any = new Vec3(3, 40, -7);
                assertEquals(0, placed.moved().of(any).minus(found.posture().parts().containsKey(name)
                        ? found.posture().parts().get(name).moved().of(any) : any).length(), 1e-6, name);
            }
        });
        long least = Long.MAX_VALUE;
        for (int k = 0; k < 100; k++) {
            final long began = System.nanoTime();
            spun.turned(found, new Turns(Map.of(TruckTurning.SHAFT, k * 0.01)));
            least = Math.min(least, System.nanoTime() - began);
        }
        System.out.printf(Locale.ROOT, "turned in %.2f ms%n", least / 1e6);
        assertTrue(least < 5e6, "a frame's worth: " + least);
    }
}
