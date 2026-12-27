package melons.innocent.ropeways.machine;

import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ropeway's line and its towers, worked out when they are asked for, and once. */
class WorkedOutOnceTest {

    private final AtomicInteger asked = new AtomicInteger();

    private Ropeway longAs(final double length) {
        return new Ropeway(new Lifts().gondola(), new Spot(0, 0, 0), new Spot(0, 0, length), (across, along) -> {
            asked.incrementAndGet();
            return along * 0.25;
        });
    }

    @Test
    void theLandIsAskedForNothingTillItsTowersAreWantedAndForNothingMoreAfter() {
        final Ropeway ropeway = longAs(60_000);
        assertEquals(0, asked.get(), "made, and nothing wanted of it");
        assertTrue(ropeway.towers() > 0);
        final int once = asked.get();
        assertTrue(once > 0);
        ropeway.course();
        ropeway.timetable();
        ropeway.rope();
        for (int tower = 0; tower < ropeway.towers(); tower++) {
            ropeway.tower(tower);
            ropeway.solid(tower);
            ropeway.drawn(tower);
        }
        assertEquals(once, asked.get(), "its towers set out once, whatever goes by them");
    }

    @Test
    void towersOfOneSizeAreOneShapeWhereverTheyStand() {
        final Ropeway ropeway = longAs(60_000);
        assertTrue(ropeway.tower(1).far() > ropeway.tower(0).far());
        assertSame(ropeway.drawn(0), ropeway.drawn(1));
        assertSame(ropeway.solid(0), ropeway.solid(1));
    }

    @Test
    void aTowerGivesWhoeverGoesAboutOnFootTheShapeTheyAskFor() {
        final Towers towers = new Towers();
        final Map<Attribute, Slot> slots = new HashMap<>(new Lines().slots());
        slots.putAll(towers.slots(new Lines()));
        final Plan plan = new Plan(slots);
        assertEquals(List.of(), plan.problems());
        assertEquals(List.of(), new Fit(towers.contracts(), plan).problems(new Needs(new Askers.SurfaceMoves(), Set.of(
                new Aspects.SolidShape())), towers.offers()));
    }

    @Test
    void aLineTooShortForItsStationsIsRefusedAndSoIsATowerItHasNot() {
        assertTrue(assertThrows(IllegalArgumentException.class, longAs(5_000)::course).getMessage().contains(
                "longer than its two stations"));
        final Ropeway ropeway = longAs(60_000);
        assertThrows(IllegalArgumentException.class, () -> ropeway.tower(ropeway.towers()));
    }
}
