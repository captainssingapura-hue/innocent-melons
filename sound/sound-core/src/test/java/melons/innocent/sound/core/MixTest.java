package melons.innocent.sound.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Voices mixed under a tuning: what is quiet untouched, what is loud bent smoothly under one and never past it, each
 * kind weighed as the tuning says; the tunings found by name, true where none is said.
 */
class MixTest {

    @Test
    void quietIsUntouchedLoudIsBentUnderOneAndEachKindIsWeighed() {
        final Mix mix = new Mix(new Tuning("half the wind", Map.of(Kind.WIND, 0.5)));
        final Block mixed = mix.mixed(List.of(new Part(Kind.ENGINE, new Block(new double[] {0.2, 0.9, 5, -5})),
                new Part(Kind.WIND, new Block(new double[] {0.2, 0, 0, 0}))));
        assertEquals(0.3, mixed.at(0), 1e-12);
        assertTrue(mixed.at(1) < 0.9 && mixed.at(1) > 0.7);
        assertTrue(mixed.at(2) < 1 && mixed.at(2) > 0.9);
        assertEquals(-mixed.at(2), mixed.at(3), 1e-12);
        double last = 0;
        for (double x = 0; x < 10; x += 0.001) {
            final double y = mix.bent(x);
            assertTrue(y >= last && y < 1 && y - last <= 0.0010001, "rising, smoothly, under one");
            last = y;
        }
    }

    @Test
    void theTuningsAreFoundByNameTrueWhereNoneIsSaid() {
        final Tunings tunings = new Tunings();
        assertEquals("true", tunings.named("").orElseThrow().name());
        assertEquals("cinematic", tunings.named("Cinematic").orElseThrow().name());
        assertTrue(tunings.named("loud").isEmpty());
        assertEquals(1, tunings.truly().of(Kind.WIND));
        assertTrue(tunings.cinematic().of(Kind.WIND) < tunings.cinematic().of(Kind.ENGINE));
        assertEquals(400, new Rate().perStep());
    }
}
