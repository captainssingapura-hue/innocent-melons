package melons.innocent.sound.voices;

/**
 * A turbocharger's voice as one step left it: how far up to full speed its shaft is spinning; how far round its
 * whistle's wave is; how strong the hiss of boost let go still is, and how many samples since it was let go; and what
 * its filters hold.
 *
 * @param shaft   how far up to full speed its shaft spins, nought to one
 * @param phase   how far round its whistle's wave is, nought to one
 * @param venting how strong the hiss of boost let go still is; nought, none under way
 * @param vented  how many samples since that boost was let go
 * @param memory  what its filters hold
 */
public record TurboState(double shaft, double phase, double venting, long vented, double[] memory) {

    public TurboState {
        memory = memory.clone();
    }

    @Override
    public double[] memory() {
        return memory.clone();
    }
}
