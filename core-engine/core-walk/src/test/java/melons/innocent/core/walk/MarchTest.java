package melons.innocent.core.walk;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.Swinging;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Movements;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The marches. A walker whose legs go by a march goes at the drill's pace whatever it is asked, in step: so many
 * paces a minute, each so long. The parade step kicks its foot out high and the quick march lifts it little. For
 * now a march leaves its arms free, as a walk does, though each drill says where it would swing them; a hand
 * that holds something is the hold's.
 */
class MarchTest {

    private final Walks walks = new Walks();
    /** The engine, with the core's part played for the surface a walker is stood on. */
    private final Cored cored = new Cored(walks);
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Under level = (spot, reach) -> spot.up() >= 0 && spot.up() <= reach
            ? Optional.of(new Stood("the square", 0, new Spot(0, 1, 0), nowhere, new Surfaces.Level(),
                    new Conditions.Dry())) : Optional.empty();

    private Walking marched(final Leaf<?> gait, final List<Leaf<?>> holds, final int ticks, final Wish wish) {
        Walking walking = new Walking(new Walker("someone").going(gait).holding(holds), new Standing(nowhere, 0),
                level, new Gravity());
        for (int tick = 0; tick < ticks; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(wish)).state();
        }
        return walking;
    }

    /** The highest either foot is lifted over {@code ticks} more of marching. */
    private double highest(final Walking from, final int ticks) {
        Walking walking = from;
        double highest = 0;
        for (int tick = 0; tick < ticks; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(new Wish(1, 0, 0, true, false))).state();
            final OnFeet on = (OnFeet) walking.standing().posture();
            highest = Math.max(highest, Math.max(on.left().lifted(), on.right().lifted()));
        }
        return highest;
    }

    @Test
    void aMarchGoesAtTheDrillsPaceWhateverItIsAskedInStep() {
        final Walking running = marched(new Movements.QuickMarch(), List.of(), 480, new Wish(1, 0, 0, true, false));
        final Walking walking = marched(new Movements.QuickMarch(), List.of(), 480, new Wish(1, 0, 0, false, false));
        assertEquals(119.0 / 60 * 75, running.standing().going().length(), 0.5, "119 paces of 75 cm a minute");
        assertEquals(running.standing().going().length(), walking.standing().going().length(), 1e-9);
        assertEquals(112.0 / 60 * 75, marched(new Movements.ParadeStep(), List.of(), 480,
                new Wish(1, 0, 0, true, false)).standing().going().length(), 0.5);
        assertEquals(65.0 / 60 * 76, marched(new Movements.BritishSlowMarch(), List.of(), 480,
                new Wish(1, 0, 0, true, false)).standing().going().length(), 0.5);
        final OnFeet on = assertInstanceOf(OnFeet.class, running.standing().posture());
        assertEquals(running.standing().stride() / 150, on.strode(), 0.05, "a turn of its gait is two paces");
        assertEquals(760, marched(new Movements.GenericWalk(), List.of(), 480, new Wish(1, 0, 0, true, false))
                .standing().going().length(), 1, "and a walk runs as it did");
    }

    @Test
    void theParadeStepKicksItsFootOutHighAndTheQuickMarchLiftsItLittle() {
        final Wish on = new Wish(1, 0, 0, true, false);
        final double parade = highest(marched(new Movements.ParadeStep(), List.of(), 240, on), 480);
        final double quick = highest(marched(new Movements.QuickMarch(), List.of(), 240, on), 480);
        final double slow = highest(marched(new Movements.BritishSlowMarch(), List.of(), 240, on), 480);
        assertEquals(0.26 * 95, parade, 0.5, "the sole a hand's breadth and more off the ground");
        assertEquals(0.09 * 95, quick, 0.5);
        assertTrue(slow < quick, "the slow march slides its foot forward low: " + slow);
    }

    @Test
    void aMarchLeavesItsArmsFreeForNowAndAHeldHandIsStillTheHolds() {
        assertEquals(new Hands(), marched(new Movements.QuickMarch(), List.of(), 2, new Wish()).standing().hands(),
                "standing, its arms hang as a walk has them");
        assertEquals(new Hands(), marched(new Movements.BritishQuickMarch(), List.of(), 300,
                new Wish(1, 0, 0, true, false)).standing().hands(), "and marching, they swing free");
        final Walking armed = marched(new Movements.ParadeStep(), List.of(new Movements.GenericOneHanded()), 300,
                new Wish(1, 0, 0, true, false));
        assertInstanceOf(Holding.class, armed.standing().hands().right(), "the sword has its hand");
        assertInstanceOf(Swinging.class, armed.standing().hands().left(), "and the other arm is free");
        assertEquals(List.of(), armed.standing().hands().warned(), "a march only accompanies: no tie");
    }

    @Test
    void aDrillSaysWhereItsArmsWouldBeSwungThoughNoArmIsYetSwungByIt() {
        final Drill british = new Drills(new Walks().movements()).of(new Movements.BritishQuickMarch())
                .orElseThrow();
        assertEquals(new Spot(18, -2, 65), british.hand(1, false), "forward, the arm straight out shoulder high");
        assertEquals(new Spot(-19, -54, -38), british.hand(0, true), "back, the left hand its mirror");
        final Drill parade = new Drills(new Walks().movements()).of(new Movements.ParadeStep()).orElseThrow();
        assertEquals(parade.hand(1, false), parade.hand(0.7, false), "snapped across the chest, and held");
        assertTrue(new Drills(new Walks().movements()).of(new Movements.GenericWalk()).isEmpty(), "a walk is no march");
        assertEquals(116, new Drills(new Walks().movements()).of(new Movements.GenericMarch()).orElseThrow().paces(),
                0, "and any march at all is marched at the common pace");
    }
}
