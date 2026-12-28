package melons.innocent.rack.vehicles;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.TruckKind;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The rigid truck on the heavy rack: how it stands, what a body and its load do to its axles, and how it runs. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RigidOnRackTest {

    private static final double STEP = 1.0 / 120;
    /** A body and its load: as much as the front axle is made for, and about as much as the law lets three axles. */
    private static final double FRONT_FULL = 6_700;
    private static final double FULL = 16_000;

    private final RackFigures rack = RackSize.HEAVY.figures();
    private final TruckOnRack truck = new TruckOnRack(new TruckChassis(TruckKind.RIGID).made());

    private Resting free(final double load, final Heights heights) {
        return new OnPosts(truck.weighed().with(truck.laden(load))).free(heights);
    }

    @Test
    void standsAsItIsDrawnAndInEveryWay() {
        final Resting level = free(0, new Heights(3));
        assertEquals(0, level.up(), 0.02);
        assertEquals(0, level.pitch(), 0.01);
        assertEquals(List.of(2_380L, 900L, 900L), level.left().stream().map(w -> Math.round(w.load())).toList());
        for (final Stationary way : Stationary.values()) {
            for (final double by : new double[] {10, 20}) {
                for (final double load : new double[] {0, FULL}) {
                    final Weighed all = truck.weighed().with(truck.laden(load));
                    assertEquals(all.kilograms(), new OnPosts(all).free(way.heights(3, by)).posts(), 0.1, way.title());
                    final Resting held = new OnPosts(all).held(way.heights(3, by));
                    assertEquals(all.kilograms(), held.posts() + held.stands(), 0.1, way.title());
                }
            }
        }
    }

    /** Its front axle, the tractor's, is full long before its driven ones are. */
    @Test
    void itsFrontAxleIsFullFirst() {
        final Resting some = free(FRONT_FULL, new Heights(3));
        final Resting full = free(FULL, new Heights(3));
        for (final Resting laden : List.of(some, full)) {
            System.out.printf(Locale.ROOT, "%.0f kg: front %.0f kg, driven %.0f and %.0f; %.1f cm up in front, driven"
                    + " axles %.2f and %.2f up; nose %.2f degrees; %.1f bar%n", laden.posts(), 2 * laden.left().get(0)
                    .load(), 2 * laden.left().get(1).load(), 2 * laden.left().get(2).load(), laden.left().get(0)
                    .travel(), laden.left().get(1).travel(), laden.left().get(2).travel(), laden.pitch(),
                    truck.bar(laden));
            assertEquals(laden.left().get(1).load(), laden.left().get(2).load(), 60);
            assertTrue(Math.abs(laden.left().get(1).travel()) < 1.5, "held up by its valve");
            assertTrue(4 * laden.left().get(1).load() < 18_144, "within what its driven axles are made for");
        }
        assertTrue(2 * some.left().get(0).load() < 5_670, "and its front one");
        assertTrue(2 * full.left().get(0).load() > 5_670, "which is not made for so much");
    }

    /** All it carries is on its own wheels: no heavier to get going than it and its load. */
    @Test
    void drivenOnTheBeltsWithAllOfItsLoad() {
        final StoodOn.Found found = new StoodOn(truck, rack).found(new StoodOn.Tried(new Heights(3), false,
                truck.laden(FULL)));
        final OnBelts belts = new OnBelts(truck, rack);
        assertEquals(8_360 + FULL, belts.road(found.resting(), truck.laden(FULL), Axles.REAR).mass(), 1);
        Moment now = truck.works().parked();
        for (int k = 0; k < 33 / STEP; k++) {
            now = truck.works().stepped(now, k < 3 / STEP ? new Driver(true, 0, 1, Lever.N, 0, Axles.REAR)
                    : new Driver(true, 0.9, 0, Lever.D, 0, Axles.REAR), belts.road(found.resting(), truck.laden(FULL),
                    Axles.REAR), STEP);
        }
        System.out.printf(Locale.ROOT, "after 30 s: %.0f km/h%n", now.going().kmh());
        assertTrue(now.going().kmh() > 50 && now.going().kmh() < 110, now.going().toString());
    }
}
