package melons.innocent.plants.leaf;

/**
 * How a blade is bent out of the flat: folded up along its middle rib, drooping toward its tip, and its edge waved.
 *
 * @param fold  how much each half rises for what it reaches across
 * @param droop how far its tip hangs under its foot, of its length
 * @param wave  how far its edge waves up and down, of its length
 * @param waves how many times along its length
 */
public record Curl(double fold, double droop, double wave, double waves) {

    /** How far out of the flat a point is that lies so far {@code across} and {@code along}, of the length. */
    double lifted(final double across, final double along, final double out) {
        return fold * Math.abs(across) - droop * along * along
                + wave * out * out * Math.sin(2 * Math.PI * waves * (along + across));
    }
}
