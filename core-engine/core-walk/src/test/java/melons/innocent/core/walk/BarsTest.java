package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Collision;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Touch;
import melons.innocent.core.step.Explained;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * What a walker makes of the things it met, by the way each pushes it. Pushed as a surface it could walk on
 * faces, it has met a surface and is not barred; nor by what it stands on, which said its step could be taken.
 * Pushed from the side, or by a slope steeper than it climbs, its going into that is taken away. Pushed from
 * above it is barred along the ground however gently the underside slopes; and in the air under a ceiling it
 * rises no further and goes on along the ground.
 */
class BarsTest {

    private final Walks walks = new Walks();
    private final Walker walker = new Walker("someone");
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Under ground = (spot, reach) -> spot.up() >= 0 && spot.up() <= reach
            ? Optional.of(new Stood("the ground", 0, new Spot(0, 1, 0), nowhere, new Surfaces.Level(),
                    new Conditions.Dry())) : Optional.empty();

    /** A walker going ahead on the ground at its walking pace. */
    private Walking walking() {
        return new Walking(walker, new Standing(nowhere, 0, new Spot(0, 0, 320), Optional.of("the ground"), 0),
                ground, new Gravity());
    }

    private Collision met(final String with, final Spot pushes) {
        return new Collision("someone", with, 0.5, new Placed(nowhere), new Touch(nowhere, pushes.unit(), 0, with));
    }

    private Explained<Walker, Walking, Stride> stepped(final Walking before) {
        return walks.simulated(before, ticker.first(), List.of(new Wish(1, 0, 0, false, false)));
    }

    /** How the walker goes after a tick ahead in which it met something that pushes it so. */
    private Explained<Walker, Walking, Stride> corrected(final Walking before, final String with,
                                                         final Spot pushes) {
        return walks.correctionS1(before, ticker.first(), stepped(before), List.of(met(with, pushes)));
    }

    @Test
    void pushedAsASurfaceItCouldWalkOnFacesItIsNotBarred() {
        final Walking before = walking();
        assertEquals(stepped(before), corrected(before, "a ramp", new Spot(0, 1, -0.75)),
                "a slope it could climb, met head on: its footing's to deal with");
        assertEquals(stepped(before), corrected(before, "a ramp", new Spot(0, 1, 0)), "nor straight up");
    }

    @Test
    void pushedFromTheSideOrByASlopeSteeperThanItClimbsItsGoingIntoThatIsTakenAway() {
        final Walking before = walking();
        assertEquals(0, corrected(before, "a wall", new Spot(0, 0, -1)).state().standing().going().along(), 1e-9);
        assertEquals(0, corrected(before, "a bank", new Spot(0, 1, -1.3)).state().standing().going().along(),
                1e-9, "steeper than it climbs, it is a side to it");
        final Spot slid = corrected(before, "a wall", new Spot(-1, 0, -1)).state().standing().going();
        assertEquals(160, slid.along(), 1e-9, "met aslant, it slides along it");
        assertEquals(-160, slid.across(), 1e-9);
    }

    @Test
    void whatItStandsOnDoesNotBarItButFromAbove() {
        final Walking before = walking();
        assertEquals(stepped(before), corrected(before, "the ground", new Spot(0, 1, -1.3)),
                "the surface said the step could be taken, and that comes first");
        assertEquals(0, corrected(before, "the ground", new Spot(0, -1, -0.1)).state().standing().going().along(),
                1e-9, "but what is over it bars it, whatever it is part of");
    }

    @Test
    void pushedFromAboveItIsBarredAlongTheGroundHoweverGentlyTheUndersideSlopes() {
        final Walking before = walking();
        assertEquals(0, corrected(before, "a deck", new Spot(0, -1, -0.06)).state().standing().going().along(),
                1e-9);
    }

    @Test
    void inTheAirUnderACeilingItRisesNoFurtherAndGoesOnAlongTheGround() {
        final Walking rising = new Walking(walker, new Standing(new Spot(0, 50, 0), 0, new Spot(0, 250, 100),
                Optional.empty(), 0), ground, new Gravity());
        final Explained<Walker, Walking, Stride> stepped = walks.simulated(rising, ticker.first(),
                List.of(new Wish()));
        final Explained<Walker, Walking, Stride> corrected = walks.correctionS1(rising, ticker.first(), stepped,
                List.of(met("a deck", new Spot(0, -1, 0))));
        assertEquals(0, corrected.state().standing().going().up(), 1e-9);
        assertEquals(100, corrected.state().standing().going().along(), 1e-9);
        assertSame(stepped.said(), corrected.said());
    }
}
