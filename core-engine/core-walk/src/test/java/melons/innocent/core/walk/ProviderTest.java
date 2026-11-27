package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A walker on its feet keeps what it stands on in its state, and asks that one thing for its surface and nothing
 * else. Walking and running about on a deck, turning, standing, gathering a jump, the world round it is never
 * asked what is under a spot; only the deck is, by its name. Where a step would leave the deck, at its edge, the
 * world is asked once what is there, and the walker goes on, on the ground it names.
 */
class ProviderTest {

    private final Walks walks = new Walks();
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);
    /** Every spot the world round the walker was asked about, whatever it stood on. */
    private final List<Spot> wide = new ArrayList<>();
    /** Every thing asked for its own surface, by its name. */
    private final List<String> named = new ArrayList<>();

    /** A deck a metre up, a hundred metres each way from its middle, over ground; each asking written down. */
    private final Under world = new Under() {
        @Override
        public Optional<Stood> under(final Spot spot, final double reach) {
            asked(spot);
            return deck(spot, reach).or(() -> ground(spot, reach));
        }

        @Override
        public Optional<Stood> on(final String provider, final Spot spot, final double reach) {
            named.add(provider);
            return provider.equals("the deck") ? deck(spot, reach) : ground(spot, reach);
        }
    };

    /** Written down, unless it is the test's own stand-in for the core that asks, which asks from far above. */
    private void asked(final Spot spot) {
        if (spot.up() < 100_000) {
            wide.add(spot);
        }
    }

    private Optional<Stood> deck(final Spot spot, final double reach) {
        final boolean over = Math.abs(spot.along()) <= 10_000 && Math.abs(spot.across()) <= 10_000;
        return over && spot.up() >= 100 && spot.up() - 100 <= reach ? Optional.of(new Stood("the deck", 100,
                new Spot(0, 1, 0), nowhere, new Surfaces.Level(), new Conditions.Dry())) : Optional.empty();
    }

    private Optional<Stood> ground(final Spot spot, final double reach) {
        return spot.up() >= 0 && spot.up() <= reach ? Optional.of(new Stood("the ground", 0, new Spot(0, 1, 0),
                nowhere, new Surfaces.Level(), new Conditions.Dry())) : Optional.empty();
    }

    private Walking stepped(final Walking walking, final int tick, final Wish wish) {
        return new Cored(walks).simulated(walking, ticker.at(tick), List.of(wish)).state();
    }

    @Test
    void onADeckItAsksTheDeckAloneAndTheWorldRoundItNothing() {
        Walking walking = new Walking(new Walker("someone"), new Standing(new Spot(0, 100, 0), 0, nowhere,
                Optional.of("the deck"), 0), world, new Gravity());
        for (int tick = 0; tick < 600; tick++) {
            // strolling, turning as it goes, then at a run, then standing and gathering a jump it does not let go
            final Wish wish = tick < 200 ? new Wish(1, 0, 0.3, false, false)
                    : tick < 400 ? new Wish(1, 0.4, -0.2, true, false) : new Wish(0, 0, 0, false, true);
            walking = stepped(walking, tick, wish);
            assertEquals(Optional.of("the deck"), walking.standing().on());
        }
        assertTrue(wide.isEmpty(), "the world round it was asked what is under " + wide.size() + " spots");
        assertTrue(named.size() >= 600 && named.stream().allMatch("the deck"::equals), "only the deck, by name");
    }

    @Test
    void whereAStepWouldLeaveWhatItStandsOnTheWorldIsAskedWhatIsThere() {
        // a low deck, a step over the ground, walked off at its end
        final Under low = new Under() {
            @Override
            public Optional<Stood> under(final Spot spot, final double reach) {
                asked(spot);
                return ground(spot, reach);
            }

            @Override
            public Optional<Stood> on(final String provider, final Spot spot, final double reach) {
                final boolean over = spot.along() <= 100 && spot.up() >= 15 && spot.up() - 15 <= reach;
                return provider.equals("the step") ? over ? Optional.of(new Stood("the step", 15, new Spot(0, 1, 0),
                        nowhere, new Surfaces.Level(), new Conditions.Dry())) : Optional.empty()
                        : ground(spot, reach);
            }
        };
        Walking walking = new Walking(new Walker("someone"), new Standing(new Spot(0, 15, 0), 0, nowhere,
                Optional.of("the step"), 0), low, new Gravity());
        for (int tick = 0; tick < 240; tick++) {
            walking = stepped(walking, tick, new Wish(1, 0, 0, false, false));
        }
        assertEquals(Optional.of("the ground"), walking.standing().on(), "down onto the ground beyond its end");
        assertEquals(0, walking.standing().feet().up(), 0);
        assertTrue(!wide.isEmpty() && wide.stream().allMatch(spot -> spot.along() > 60),
                "asked only as it came to the end: " + wide.size() + " times");
    }
}
