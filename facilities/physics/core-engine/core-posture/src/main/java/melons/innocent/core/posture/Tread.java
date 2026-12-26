package melons.innocent.core.posture;

/**
 * Where both feet of something on two legs are through a walk, in the world ({@link Step}).
 *
 * @param left  its left foot
 * @param right its right foot
 */
public record Tread(Step left, Step right) {

    /** The step of {@code leg}. */
    public Step of(final Leg leg) {
        return leg == Leg.LEFT ? left : right;
    }
}
