package melons.innocent.glm.voice;

import melons.innocent.extended.alone.EngineRuns;
import melons.innocent.glm.alone.PetrolRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Starter;
import melons.innocent.sound.voices.PistonState;

import java.util.List;

/**
 * The GLM motorcycle's twin running, heard through the motorcycle's own pipes ({@link TwinVoice}).
 *
 * <p>Claude's estimates, all of how it runs: how hard it pulls, 140 newton metres at the most as the motorcycle's ride
 * has it, and 100 kilowatts, as big twins of its size have; and what it takes to turn over, how hard it is to speed up
 * and what starts it.
 */
record TwinRuns() {

    /** It. */
    EngineRuns<PistonState> runs() {
        return new PetrolRuns(GlmAlone.TWIN.title(), new Motor("V2", new Pulling(List.of(new Pulling.At(1_100, 85),
                new Pulling.At(2_500, 110), new Pulling.At(4_000, 126), new Pulling.At(6_250, 140),
                new Pulling.At(7_750, 124), new Pulling.At(9_500, 92))), 1_100, 9_500, 8, 0.0012, 0.04,
                new Starter(45, 500, 300)), new TwinVoice().spec());
    }
}
