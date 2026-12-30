package melons.innocent.sound.voices;

/**
 * The voice of gas turbines as one step left it.
 *
 * @param rounds how far round the core of each has turned, nought to one
 * @param memory what its filters hold
 */
public record GasTurbineState(double[] rounds, double[] memory) {

    public GasTurbineState {
        rounds = rounds.clone();
        memory = memory.clone();
    }

    @Override
    public double[] rounds() {
        return rounds.clone();
    }

    @Override
    public double[] memory() {
        return memory.clone();
    }
}
