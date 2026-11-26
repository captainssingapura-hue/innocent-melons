package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * How a walker stands and goes at a tick: its state, a value, which the core keeps and only an engine's answer
 * replaces.
 *
 * @param feet     where its feet are, in the world
 * @param yaw      which way it faces, in degrees as a compass has them: nothing ahead, turning toward the right
 * @param going    how it is going over the ground, in centimetres a second
 * @param on       what it stands on; nothing, where it is in the air
 * @param stride   how far it has gone on its feet, against whatever it stood on: what a gait is drawn from
 * @param gathered how long it has been gathering itself for a jump, in seconds: nothing, where it is not
 * @param reached  how far its feet have been reached off the path of its jump, in the air: nothing, on its feet
 */
public record Standing(Spot feet, double yaw, Spot going, Optional<String> on, double stride, double gathered,
                       Spot reached) {

    /** Standing or going so, gathering nothing and reaching nowhere. */
    public Standing(final Spot feet, final double yaw, final Spot going, final Optional<String> on,
                    final double stride) {
        this(feet, yaw, going, on, stride, 0, new Spot(0, 0, 0));
    }

    /** A walker set down at {@code feet} facing {@code yaw}, not going anywhere, not yet standing on anything. */
    public Standing(final Spot feet, final double yaw) {
        this(feet, yaw, new Spot(0, 0, 0), Optional.empty(), 0);
    }

    /** Whether it is on its feet. */
    public boolean afoot() {
        return on.isPresent();
    }

    /** The same, its feet at {@code at} and going as {@code way} says: put right for what stood in its path. */
    public Standing moved(final Spot at, final Spot way) {
        return new Standing(at, yaw, way, on, stride, gathered, reached);
    }

    /** The same, having gathered itself for a jump for so many {@code seconds} in all. */
    public Standing gathering(final double seconds) {
        return new Standing(feet, yaw, going, on, stride, seconds, reached);
    }

    /** The same, its feet reached so far off the path of its jump. */
    public Standing reaching(final Spot off) {
        return new Standing(feet, yaw, going, on, stride, gathered, off);
    }
}
