package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Slid;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * Only what is ahead: the circle's share within so many degrees to either side of the way the eye looks, nothing beyond
 * so many more, and between them between. It spares what is beside and behind, and so the land changes when whoever
 * looks turns round, though nobody has moved. Here to be held against the others.
 *
 * @param within how many degrees to either side it is whole
 * @param beyond how many to either side there is none of it
 */
public record Ahead(double within, double beyond) implements Boundary {

    /** As wide as a walk's picture in a wide window, some thirty-eight degrees to either side, and hardly more. */
    public Ahead() {
        this(32, 42);
    }

    @Override
    public String name() {
        return "ahead";
    }

    @Override
    public String said() {
        return "A sector ahead only: turning changes it";
    }

    @Override
    public Real mixed(final Slid given) {
        final Real across = given.from().across();
        final Real along = given.from().along();
        final Real far = across.times(across).plus(along.times(along)).root().most(new Real(1));
        final Real toward = across.times(given.wayAcross()).plus(along.times(given.wayAlong())).over(far);
        final double edge = Math.cos(Math.toRadians(beyond));
        final Real side = toward.less(new Real(edge)).over(Math.cos(Math.toRadians(within)) - edge).held(0, 1);
        return new Round().mixed(given).times(side);
    }

    @Override
    public boolean reaches(final Bounds box, final Vec3 eye, final Vec3 ahead, final Band band) {
        if (!new Round().reaches(box, eye, ahead, band)) {
            return false;
        }
        // the sector is taken to be as much wider as the box's own corners are off its middle, seen from the eye
        final Spot middle = box.middle();
        final double x = middle.across() - eye.x();
        final double z = middle.along() - eye.z();
        final double far = Math.hypot(x, z);
        final double half = Math.hypot(box.most().across() - middle.across(), box.most().along() - middle.along());
        if (far <= half) {
            return true;
        }
        final double off = Math.toDegrees(Math.acos(Math.clamp((x * ahead.x() + z * ahead.z()) / far, -1, 1)));
        return off - Math.toDegrees(Math.asin(half / far)) < beyond;
    }
}
