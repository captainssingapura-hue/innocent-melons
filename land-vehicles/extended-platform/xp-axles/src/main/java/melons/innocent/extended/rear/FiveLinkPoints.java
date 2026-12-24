package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;

/**
 * The points an independent rear axle of five links a side is made to, on its right: each link from the subframe out
 * to the wheel's carrier; the spring and the damper, both standing on the lower rear link; and the subframe's mounts to
 * the platform. Which are where is each platform's own.
 */
public interface FiveLinkPoints extends WheelEnd {

    /** The point {@code x} out from the middle, {@code up} over the wheels' middle, {@code along} ahead of the axle. */
    Vec3 at(double x, double up, double along);

    Vec3 upperFrontInner();

    Vec3 upperFrontOuter();

    Vec3 upperRearInner();

    Vec3 upperRearOuter();

    /** The lower rear link's, which carries the spring. */
    Vec3 springInner();

    Vec3 springOuter();

    Vec3 lowerFrontInner();

    Vec3 lowerFrontOuter();

    Vec3 toeInner();

    Vec3 toeOuter();

    /** Where the spring sits on its link, and its top on the platform. */
    Vec3 springSeat();

    Vec3 springTop();

    /** Where the damper's foot is on the spring's link, and its top on the platform. */
    Vec3 damperFoot();

    Vec3 damperTop();

    /** The subframe's mounts to the platform: ahead of the axle and behind it. */
    Vec3 mountFront();

    Vec3 mountBack();

    /** How far the upper front link is arched over, in its middle. */
    default double arch() {
        return 3.5;
    }

    /** How far the toe link is bowed ahead, in its middle; less than nought, back. */
    default double toeBow() {
        return 4;
    }
}
