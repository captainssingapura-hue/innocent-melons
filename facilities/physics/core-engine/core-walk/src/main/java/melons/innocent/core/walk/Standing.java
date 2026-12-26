package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Upright;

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
 * @param flying   whether its jets carry it
 * @param gear     which gear its jets are in, flying or not
 * @param posture  what its body is doing: the finest part of its state, which whoever draws it draws from
 * @param hands    what its arms are doing, by whichever movement wanted each hand most
 */
public record Standing(Spot feet, double yaw, Spot going, Optional<String> on, double stride, double gathered,
                       Spot reached, boolean flying, Gear gear, Upright posture, Hands hands) {

    /** Standing so, its arms free. */
    public Standing(final Spot feet, final double yaw, final Spot going, final Optional<String> on,
                    final double stride, final double gathered, final Spot reached, final boolean flying,
                    final Gear gear, final Upright posture) {
        this(feet, yaw, going, on, stride, gathered, reached, flying, gear, posture, new Hands());
    }

    /** Standing or going so, gathering nothing, reaching nowhere, not flying, its jets in their third gear. */
    public Standing(final Spot feet, final double yaw, final Spot going, final Optional<String> on,
                    final double stride) {
        this(feet, yaw, going, on, stride, 0, new Spot(0, 0, 0), false, Gear.THIRD, new InTheAir(), new Hands());
    }

    /** A walker set down at {@code feet} facing {@code yaw}, not going anywhere, not yet standing on anything. */
    public Standing(final Spot feet, final double yaw) {
        this(feet, yaw, new Spot(0, 0, 0), Optional.empty(), 0);
    }

    /** Whether it is on its feet. */
    public boolean afoot() {
        return on.isPresent();
    }

    /** The same, come onto {@code provider}: its feet at {@code at}, going as {@code way} says, reaching nowhere. */
    public Standing onto(final String provider, final Spot at, final Spot way) {
        return new Standing(at, yaw, way, Optional.of(provider), stride, gathered, new Spot(0, 0, 0), flying, gear,
                posture, hands);
    }

    /** The same, its feet at {@code at} and going as {@code way} says: put right for what stood in its path. */
    public Standing moved(final Spot at, final Spot way) {
        return new Standing(at, yaw, way, on, stride, gathered, reached, flying, gear, posture, hands);
    }

    /** The same, having gathered itself for a jump for so many {@code seconds} in all. */
    public Standing gathering(final double seconds) {
        return new Standing(feet, yaw, going, on, stride, seconds, reached, flying, gear, posture, hands);
    }

    /** The same, its feet reached so far off the path of its jump. */
    public Standing reaching(final Spot off) {
        return new Standing(feet, yaw, going, on, stride, gathered, off, flying, gear, posture, hands);
    }

    /** The same, carried by its jets or not, and they in {@code in}. */
    public Standing flown(final boolean carried, final Gear in) {
        return new Standing(feet, yaw, going, on, stride, gathered, reached, carried, in, posture, hands);
    }

    /** The same, its arms doing as {@code held} says. */
    public Standing handed(final Hands held) {
        return new Standing(feet, yaw, going, on, stride, gathered, reached, flying, gear, posture, held);
    }

    /** The same, its body doing as {@code held} says. */
    public Standing posed(final Upright held) {
        return new Standing(feet, yaw, going, on, stride, gathered, reached, flying, gear, held, hands);
    }
}
