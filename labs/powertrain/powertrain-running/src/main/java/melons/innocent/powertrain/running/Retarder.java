package melons.innocent.powertrain.running;

/**
 * An engine's own brake: with its throttle shut it lets go, near the top of each stroke, the air it has squeezed, and
 * so holds back what turns it.
 *
 * @param holds how hard it holds the crank back, over the engine's own drag, on in every cylinder, by how fast it turns
 * @param from  how fast the engine must turn for it to be put on, in turns a minute
 */
public record Retarder(Pulling holds, double from) {

    public Retarder {
        if (!(from > 0)) {
            throw new IllegalArgumentException("put on over some speed: " + from);
        }
    }

    /** How hard at {@code revs}, on in so {@code much} of its cylinders, in newton metres. */
    public double held(final double much, final double revs) {
        return much * holds.pull(revs);
    }
}
