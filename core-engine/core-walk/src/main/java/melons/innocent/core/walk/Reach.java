package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

/**
 * The reach of a walker's feet in the air: the engine under the one for the air that lets a jump be placed. A
 * walker in the air cannot bend its path, having nothing to push against; but it can stretch its feet a little off
 * that path, the way one reaches a leg for a ledge. So where it is asked to go, its feet are moved toward that way,
 * quickly, and never further off the path of its jump than its reach. Its going is not changed: once down, it
 * goes on as its jump left it.
 *
 * <p>All that the reach is is here, so it can be made finer by itself.
 */
record Reach() {

    /** How long a walker takes to reach as far as it can, in seconds. */
    private static final double TAKES = 0.25;

    /**
     * How far off the path of its jump a walker's feet are reached, so many {@code seconds} on: from
     * {@code reached}, toward the way it is asked to go, facing {@code yaw}; as it was, asked nowhere.
     */
    Spot of(final Walker walker, final Spot reached, final Wish wish, final double yaw, final double seconds) {
        if (!wish.going() || walker.reaches() <= 0) {
            return reached;
        }
        final Spot toward = wish.wanted(walker, yaw).unit().times(walker.reaches());
        final Spot lacks = toward.minus(reached);
        final double most = walker.reaches() / TAKES * seconds;
        return lacks.length() <= most ? toward : reached.plus(lacks.unit().times(most));
    }
}
