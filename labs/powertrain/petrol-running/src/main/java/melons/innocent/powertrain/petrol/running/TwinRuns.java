package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.petrol.running.PetrolRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Starter;
import melons.innocent.sound.voices.PistonState;

import java.util.List;

/**
 * The range's twin running, heard through the pipes it is given ({@link TwinVoice}): a motorcycle's.
 *
 * <p>Claude's estimates, all of how it runs: how hard it pulls, 140 newton metres at the most, and 100 kilowatts, as
 * big twins of its size have; and what it takes to turn over, how hard it is to speed up and what starts it.
 *
 * @param title what it is called
 * @param pipes its exhaust and its way in
 */
public record TwinRuns(String title, TwinPipes pipes) {

    /** How it runs. */
    public EngineRuns<PistonState> runs() {
        return new PetrolRuns(title, new Motor("V2", new Pulling(List.of(new Pulling.At(1_100, 85),
                new Pulling.At(2_500, 110), new Pulling.At(4_000, 126), new Pulling.At(6_250, 140),
                new Pulling.At(7_750, 124), new Pulling.At(9_500, 92))), 1_100, 9_500, 8, 0.0012, 0.04,
                new Starter(45, 500, 300)), new TwinVoice(pipes).spec());
    }

    /** With its parts. */
    public EngineAlone<PistonState> alone() {
        return new PetrolAlone<>(new EngineRange().v2(), runs());
    }
}
