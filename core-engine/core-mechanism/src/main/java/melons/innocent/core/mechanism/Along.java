package melons.innocent.core.mechanism;

/**
 * Where a carriage is along its way and how fast it goes.
 *
 * @param far   how far from where its way begins, in centimetres
 * @param going how fast, in centimetres a second; less than nothing, back
 */
public record Along(double far, double going) {

    /** Standing where its way begins. */
    public Along() {
        this(0, 0);
    }
}
