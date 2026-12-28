package melons.innocent.glm.running;

import melons.innocent.glm.motorcycle.Motorcycle;
import melons.innocent.glm.motorcycle.Piping;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.petrol.running.TwinPipes;
import melons.innocent.powertrain.petrol.running.TwinRuns;
import melons.innocent.powertrain.petrol.running.TwinVoice;
import melons.innocent.sound.voices.PistonState;

/**
 * The motorcycle's V twin by itself, heard through the motorcycle's own exhaust: its headers as long as the very
 * pipes it is drawn with, and its muffler with the room that has ({@link Piping}). What the motorcycle goes by and
 * what a bench tries are this one.
 */
public record MotorcycleAlone() {

    private static final double METRE = 100;

    /** What it is heard by. */
    public TwinVoice voice() {
        return new TwinVoice(pipes());
    }

    /** How it runs. */
    public EngineRuns<PistonState> runs() {
        return twin().runs();
    }

    /** With its parts. */
    public EngineAlone<PistonState> alone() {
        return twin().alone();
    }

    private TwinRuns twin() {
        return new TwinRuns("The motorcycle's V twin", pipes());
    }

    private TwinPipes pipes() {
        final Piping piped = new Motorcycle().piping();
        return new TwinPipes(piped.front(), piped.rear(), piped.collector(), piped.muffler(), piped.tail(),
                piped.tailRound(), piped.room() / (METRE * METRE * METRE), piped.intake());
    }
}
