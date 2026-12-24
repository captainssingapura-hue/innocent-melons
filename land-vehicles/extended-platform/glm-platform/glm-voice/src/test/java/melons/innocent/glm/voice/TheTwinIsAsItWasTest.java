package melons.innocent.glm.voice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import org.junit.jupiter.api.Test;

/**
 * The motorcycle's twin sounds bit for bit as it did before the cars were heard: its samples, pulled through its
 * range and driven roughly, hashed, against the hash they had before a turbine could be fitted to a piston voice.
 */
class TheTwinIsAsItWasTest {

    /** The hash of the twin's samples, worked out on the voice as it was before any car was heard. */
    private static final int BEFORE = 1_601_115_531;

    @Test
    void theTwinsSamplesAreBitForBitAsTheyWereBeforeTheCarsWereHeard() {
        final PistonSpec twin = new TwinVoice().spec();
        final Sweeps sweeps = new Sweeps();
        final List<EngineFacts> facts = new ArrayList<>(sweeps.pulled(twin.idle(), twin.limit()));
        facts.addAll(sweeps.rough(twin.idle(), twin.limit()));
        final double[] heard = new Rendering().rendered(new PistonVoice(twin, 3), facts);
        final int hash = Arrays.hashCode(heard);
        System.out.println("the twin's samples hash to " + hash + " over " + heard.length + " samples");
        assertEquals(BEFORE, hash, "the twin's samples, bit for bit");
    }
}
