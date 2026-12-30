package melons.innocent.sound.voices;

/**
 * A rotor's voice as one step left it.
 *
 * @param round  how far round it has turned, nought to one
 * @param memory what its filters hold
 */
public record RotorState(double round, double[] memory) {

    public RotorState {
        memory = memory.clone();
    }

    @Override
    public double[] memory() {
        return memory.clone();
    }
}
