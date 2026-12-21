package melons.innocent.sound.voices;

import java.util.List;

/**
 * A piston engine's voice between two steps, everything it carries over: where its crank is in the cycle, the pulses
 * still under way, what is travelling in each cylinder's pipe, in its tail and in its intake, and what its filters
 * remember. A value; kept with a run, the voice takes up exactly where it was.
 *
 * @param crank  where the crank is in the cycle, in degrees
 * @param pulses the pulses under way
 * @param pipes  what is in each cylinder's pipe, in the spec's order
 * @param tail   what is in the tail
 * @param intake what is in the intake
 * @param memory what its filters remember
 */
public record PistonState(double crank, List<Pulse> pulses, List<Rails> pipes, Rails tail, Rails intake,
                          double[] memory) {

    public PistonState {
        pulses = List.copyOf(pulses);
        pipes = List.copyOf(pipes);
        memory = memory.clone();
    }

    @Override
    public double[] memory() {
        return memory.clone();
    }
}
