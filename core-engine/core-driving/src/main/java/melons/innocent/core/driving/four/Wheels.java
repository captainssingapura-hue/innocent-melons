package melons.innocent.core.driving.four;

/** Which of a car's wheels its drivetrain turns: and so whose load sets how hard it can pull. */
public enum Wheels {

    /** The front two. */
    FRONT,
    /** The back two. */
    REAR,
    /** All four, shared as the weight is shared standing. */
    ALL;

    /** How much of the pull the front wheels take, as a share, the weight standing {@code front} on them. */
    double front(final double front) {
        return switch (this) {
            case FRONT -> 1;
            case REAR -> 0;
            case ALL -> front;
        };
    }
}
