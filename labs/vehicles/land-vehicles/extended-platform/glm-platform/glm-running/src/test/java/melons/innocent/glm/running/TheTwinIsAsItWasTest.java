package melons.innocent.glm.running;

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
 * The motorcycle's twin sounds bit for bit as it last was meant to: its samples, pulled through its
 * range and driven roughly, hashed, against the hash they had then.
 */
class TheTwinIsAsItWasTest {

    /**
     * The hash of the twin's samples, worked out when a shut throttle no longer made it misfire and bang,
     * and turning slowly its gas came at once.
     */
    private static final int BEFORE = -1_428_266_097;

    @Test
    void theTwinsSamplesAreBitForBitAsTheyWereBeforeTheCarsWereHeard() {
        final PistonSpec twin = new MotorcycleAlone().voice().spec();
        final Sweeps sweeps = new Sweeps();
        final List<EngineFacts> facts = new ArrayList<>(sweeps.pulled(twin.idle(), twin.limit()));
        facts.addAll(sweeps.rough(twin.idle(), twin.limit()));
        final double[] heard = new Rendering().rendered(new PistonVoice(twin, 3), facts);
        final int hash = Arrays.hashCode(heard);
        System.out.println("the twin's samples hash to " + hash + " over " + heard.length + " samples");
        assertEquals(BEFORE, hash, "the twin's samples, bit for bit");
    }
}
