package melons.innocent.sound.device;

import static org.junit.jupiter.api.Assertions.assertEquals;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Recent;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;
import org.junit.jupiter.api.Test;

/**
 * A voice played live, stepped by hand: each step the latest facts it was told, its samples to the destination and to
 * whatever looks at them, 400 a step; and where no sound is wanted, silence that says so.
 */
class LiveTest {

    @Test
    void eachStepIsTheLatestFactsFourHundredSamplesToTheDestinationAndTheLook() {
        final Voice<Double, Long> level = new Voice<>() {
            @Override
            public Long rest() {
                return 0L;
            }

            @Override
            public Sounded<Long> sounded(final Long before, final Double was, final Double now, final Tick tick) {
                final double[] s = new double[400];
                java.util.Arrays.fill(s, now);
                return new Sounded<>(before + 1, new Block(s));
            }
        };
        final Silence silence = new Silence();
        final Recent recent = new Recent(1_000);
        try (Live<Double, Long> live = new Live<>(level, 0.1, silence, recent, new Rate())) {
            live.stepped();
            live.told(0.5);
            live.stepped();
            live.stepped();
        }
        assertEquals(1_200, silence.samples());
        assertEquals(0.1, silence.heard()[399]);
        assertEquals(0.5, silence.heard()[400]);
        assertEquals(0.5, recent.samples()[999]);
        assertEquals(0.1, recent.samples()[0]);
        assertEquals(1_200, recent.taken());
        System.setProperty("sound", "false");
        try (Destination none = new Outlets().live(true)) {
            assertEquals("silence: no sound was wanted", none.said());
        } finally {
            System.clearProperty("sound");
        }
    }
}
