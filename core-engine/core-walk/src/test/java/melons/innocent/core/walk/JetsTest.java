package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Globe;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The jets, by themselves and as the walking engine picks them. They are a held hover: asked nothing, a walker
 * they carry stays where it is, whatever the world's pull; asked ahead, it comes to its gear's pace, and a quarter
 * of it where it is not asked to run; it climbs and sinks as it is asked; its gears go up and down between the
 * first and the last; level over a low ledge, it lifts over it; and sinking onto the ground it is on its feet, its
 * jets off. Asked, a walker on its feet takes off; asked again in the air, its jets are off and it falls.
 */
class JetsTest {

    private final Walker walker = new Walker("someone");
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Jets jets = new Jets(new Saying(new Explaining(true)));
    private final Walks walks = new Walks();
    /** The engine, with the core's part played for the surface a walker is stood on. */
    private final Cored cored = new Cored(walks);
    private final Wish fast = new Wish(1, 0, 0, true, false);

    /** Ground at nothing, with a ledge fifteen centimetres high beyond two metres along. */
    private Under ground() {
        return (spot, reach) -> {
            final double high = spot.along() > 200 ? 15 : 0;
            return spot.up() >= high && spot.up() - high <= reach ? Optional.of(new Stood("the ground", high,
                    new Spot(0, 1, 0), nowhere, new Surfaces.Level(), new Conditions.Dry())) : Optional.empty();
        };
    }

    /** A walker hovering so high, in a world that pulls as {@code globe} does. */
    private Walking hovering(final double up, final Globe globe) {
        return new Walking(walker, new Standing(new Spot(0, up, 0), 0).flown(true, Gear.THIRD), ground(),
                new Gravity(globe));
    }

    private Walking after(final Walking from, final int ticks, final Wish wish) {
        Walking walking = from;
        for (int tick = 0; tick < ticks; tick++) {
            walking = walking.stood(jets.stepped(walking, wish, ticker.first().seconds()).next());
        }
        return walking;
    }

    @Test
    void askedNothingItStaysWhereItIsWhateverTheWorldsPull() {
        for (final Globe globe : Globe.values()) {
            final Standing held = after(hovering(500, globe), 600, new Wish()).standing();
            assertEquals(new Spot(0, 500, 0), held.feet(), globe + ": five seconds on, where it was");
            assertTrue(held.flying() && !held.afoot());
        }
    }

    @Test
    void askedAheadItComesToItsGearsPaceAndAQuarterOfItNotAtARunAndStopsWhenLetGo() {
        final double third = 70 * 100_000 / 3_600.0;
        final Walking flying = after(hovering(500, Globe.EARTH), 360, fast);
        assertEquals(third, flying.standing().going().along(), 0.1, "seventy kilometres an hour");
        assertEquals(500, flying.standing().feet().up(), 0, "and level");
        assertEquals(third / 4, after(hovering(500, Globe.EARTH), 360, new Wish(1, 0, 0, false, false)).standing()
                .going().along(), 0.1);
        assertTrue(after(flying, 360, new Wish()).standing().going().length() < 0.1, "let go, it holds its place");
        final Stride why = jets.stepped(flying, fast, ticker.first().seconds()).why();
        assertEquals(Gear.THIRD, assertInstanceOf(Stride.Jetted.class, why).gear());
    }

    @Test
    void itClimbsAndSinksAsItIsAsked() {
        final Wish climb = new Wish(0, 0, 0, true, false, false, 1, 0);
        final Walking up = after(hovering(500, Globe.EARTH), 360, climb);
        assertEquals(800, up.standing().going().up(), 0.1, "eight metres a second, at most");
        assertTrue(up.standing().feet().up() > 2_500);
        final Walking down = after(up, 120, new Wish(0, 0, 0, true, false, false, -1, 0));
        assertTrue(down.standing().feet().up() < up.standing().feet().up(), "and sinking, it comes down");
    }

    @Test
    void itsGearsGoUpAndDownBetweenTheFirstAndTheLast() {
        final Wish up = new Wish(0, 0, 0, true, false, false, 0, 1);
        final Wish down = new Wish(0, 0, 0, true, false, false, 0, -1);
        assertEquals(Gear.FOURTH, after(hovering(500, Globe.EARTH), 1, up).standing().gear());
        assertEquals(Gear.FIFTH, after(hovering(500, Globe.EARTH), 9, up).standing().gear(), "no further up");
        assertEquals(Gear.FIRST, after(hovering(500, Globe.EARTH), 9, down).standing().gear(), "nor down");
        final Walking fifth = after(after(hovering(500, Globe.EARTH), 2, up), 480, fast);
        assertEquals(150 * 100_000 / 3_600.0, fifth.standing().going().along(), 0.1, "150 km an hour in the fifth");
    }

    @Test
    void levelOverALowLedgeItLiftsOverIt() {
        final Walking over = after(hovering(0, Globe.EARTH), 240, new Wish(1, 0, 0, false, false));
        assertTrue(over.standing().feet().along() > 300, "past where the ledge begins");
        assertEquals(15, over.standing().feet().up(), 0, "its feet at the ledge's top, not inside it");
        assertTrue(over.standing().flying(), "still carried");
    }

    @Test
    void sinkingOntoTheGroundItIsOnItsFeetAndItsJetsAreOff() {
        final Walking down = after(hovering(30, Globe.EARTH), 120, new Wish(0, 0, 0, true, false, false, -1, 0));
        assertEquals(0, down.standing().feet().up(), 0);
        assertFalse(down.standing().flying(), "its jets off");
        assertEquals(Optional.of("the ground"), down.standing().on());
        assertEquals(Gear.THIRD, down.standing().gear(), "in the gear they were");
    }

    @Test
    void askedAWalkerOnItsFeetTakesOffAndAskedAgainItFalls() {
        final Wish toggle = new Wish(0, 0, 0, true, false, true, 0, 0);
        final Wish climb = new Wish(0, 0, 0, true, false, false, 1, 0);
        Walking walking = new Walking(walker, new Standing(nowhere, 0, nowhere, Optional.of("the ground"), 0),
                ground(), new Gravity());
        walking = cored.simulated(walking, ticker.first(), List.of(toggle)).state();
        assertTrue(walking.standing().flying() && !walking.standing().afoot(), "off its feet, carried");
        for (int tick = 0; tick < 120; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(climb)).state();
        }
        final double high = walking.standing().feet().up();
        assertTrue(high > 500 && walking.standing().flying(), "a second's climb up: " + high);
        walking = cored.simulated(walking, ticker.first(), List.of(toggle)).state();
        assertFalse(walking.standing().flying(), "its jets off");
        for (int tick = 0; tick < 600; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(new Wish())).state();
        }
        assertEquals(0, walking.standing().feet().up(), 0, "and it has fallen to the ground");
        assertTrue(walking.standing().afoot());
    }
}
