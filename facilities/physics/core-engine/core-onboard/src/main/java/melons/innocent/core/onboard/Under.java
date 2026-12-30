package melons.innocent.core.onboard;

import melons.innocent.core.flying.Flight;

/**
 * What an aeroplane is over, as what looks down from it finds it: only near the ground.
 *
 * @param far   how high over that its wheels are; without end, too high to tell
 * @param rises how fast that comes up under it as it goes, in metres a second
 */
public record Under(double far, double rises) {

    /** Too high to tell. */
    public Under() {
        this(Double.POSITIVE_INFINITY, 0);
    }

    /** As {@code now} is over it. */
    Under(final Flight now) {
        this(now.below().map(near -> near.far()).orElse(Double.POSITIVE_INFINITY), now.below().map(near -> -(now.moves()
                .goes().across() * near.out().across() + now.moves().goes().along() * near.out().along()) / near.out()
                        .up()).orElse(0.0));
    }
}
