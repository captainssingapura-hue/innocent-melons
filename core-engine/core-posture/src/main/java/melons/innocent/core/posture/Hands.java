package melons.innocent.core.posture;

import java.util.List;

/**
 * What both arms of a body are doing, and what was said of any tie for a hand. A body with no arms is handed
 * these as any other is, and they fall away.
 *
 * @param left   its left arm
 * @param right  its right arm
 * @param warned what is to be said of a hand two movements wanted as much
 */
public record Hands(Arm left, Arm right, List<String> warned) {

    /** Both arms free. */
    public Hands() {
        this(new Swinging(), new Swinging(), List.of());
    }

    /** These hands, a share of the way to {@code next}. */
    public Hands toward(final Hands next, final double share) {
        return new Hands(left.toward(next.left, share), right.toward(next.right, share),
                share < 0.5 ? warned : next.warned);
    }
}
