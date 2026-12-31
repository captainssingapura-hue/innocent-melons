package melons.innocent.sound.voices;

/**
 * The air's voice as one step left it.
 *
 * @param round  how far through its beat the reed is, nought to one
 * @param memory what its filters hold
 */
public record AirState(double round, double[] memory) {

    public AirState {
        memory = memory.clone();
    }

    @Override
    public double[] memory() {
        return memory.clone();
    }
}
