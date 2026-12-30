package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The air going past: louder the faster, silent when still, and the reed heard only when it is blown. */
class AirVoiceTest {

    private final AirVoice voice = new AirVoice(3);

    /** How loud it is on the whole, told the same for a while. */
    private double loud(final AirFacts facts) {
        AirState state = voice.rest();
        double all = 0;
        int many = 0;
        for (int step = 0; step < 60; step++) {
            final var sounded = voice.sounded(state, facts, facts, new Tick(step, 120));
            state = sounded.state();
            final Block block = sounded.block();
            for (int i = 0; step >= 20 && i < block.size(); i++) {
                all += block.at(i) * block.at(i);
                many++;
            }
        }
        return Math.sqrt(all / many);
    }

    @Test
    void theFasterTheLouderAndStillItIsSilent() {
        assertEquals(0, loud(new AirFacts()), 1e-12);
        final double slow = loud(new AirFacts(30, 0));
        final double fast = loud(new AirFacts(60, 0));
        assertTrue(slow > 0 && fast > 3 * slow && fast < 0.2, slow + ", " + fast);
    }

    @Test
    void theReedIsHeardOverItWhenItIsBlown() {
        assertTrue(loud(new AirFacts(28, 1)) > 3 * loud(new AirFacts(28, 0)));
    }
}
