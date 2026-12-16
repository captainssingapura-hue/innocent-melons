package melons.innocent.lifts.spec;

/**
 * The room a building leaves for lifts, clear inside its walls, in centimetres.
 *
 * @param wide across, as one stands before its doors
 * @param deep from its back wall to its front one
 */
public record Shaft(double wide, double deep) {

    public Shaft {
        if (!(wide > 0) || !(deep > 0)) {
            throw new IllegalArgumentException("a shaft of some size, not " + wide + " by " + deep);
        }
    }
}
