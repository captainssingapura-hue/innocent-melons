package melons.innocent.frame.pickup.spec;

/**
 * Where something the frame carries is hung by a bolt across the frame. In centimetres.
 *
 * @param name  what it is called
 * @param out   how far to the right of the frame's middle its middle is; to the left less than nought
 * @param up    how high it is over the ground
 * @param along where it is along the frame, ahead of the front axle; behind it less than nought
 */
public record MountEye(String name, double out, double up, double along) {
}
