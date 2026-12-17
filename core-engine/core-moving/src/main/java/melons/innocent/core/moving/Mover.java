package melons.innocent.core.moving;

import java.util.Optional;

/**
 * What moves one thing's parts, and only those: told how it was it gives how it is a tick on. It keeps nothing, and
 * knows of no solid, no scene and nobody who rides. How heavy and how big what it moves is, and what drives that, are
 * its own.
 */
public interface Mover {

    /** Whether there is nothing to be done for one that is as it was {@code before}, and it is not even asked. */
    default boolean idle(final Optional<Posing> before) {
        return false;
    }

    /**
     * Its state a tick of so many {@code seconds} on.
     *
     * @param before  as it was; nothing, where it has never moved
     * @param felt    what is in its parts' way and what is on them
     * @param seconds how long a tick is
     */
    Posing ticked(Optional<Posing> before, Felt felt, double seconds);
}
