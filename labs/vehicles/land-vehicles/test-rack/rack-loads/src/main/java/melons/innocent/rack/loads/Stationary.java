package melons.innocent.rack.loads;

import melons.innocent.rack.spec.Heights;

/**
 * The ways a vehicle is stood still on the rack to see what each wheel carries: the posts of its foremost axle and of
 * its hindmost up or down, those between level.
 */
public enum Stationary {

    LEVEL("Level", 0, 0, 0, 0),
    FRONT_WHEEL_UP("One front wheel on a kerb", 1, 0, 0, 0),
    REAR_WHEEL_UP("One rear wheel on a kerb", 0, 0, 0, 1),
    FRONT_WHEEL_DOWN("One front wheel in a hole", -1, 0, 0, 0),
    CROSSED("Two opposite wheels up", 1, 0, 0, 1),
    SIDE_SLOPE("Its left side up", 1, 0, 1, 0),
    NOSE_UP("Its nose up", 1, 1, 0, 0);

    private final String title;
    private final int frontLeft;
    private final int frontRight;
    private final int rearLeft;
    private final int rearRight;

    Stationary(final String title, final int frontLeft, final int frontRight, final int rearLeft,
               final int rearRight) {
        this.title = title;
        this.frontLeft = frontLeft;
        this.frontRight = frontRight;
        this.rearLeft = rearLeft;
        this.rearRight = rearRight;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** The posts of a vehicle of {@code axles}, as much as {@code by} centimetres up or down. */
    public Heights heights(final int axles, final double by) {
        final int last = axles - 1;
        return new Heights(axles).left(0, frontLeft * by).right(0, frontRight * by).left(last, rearLeft * by)
                .right(last, rearRight * by);
    }
}
