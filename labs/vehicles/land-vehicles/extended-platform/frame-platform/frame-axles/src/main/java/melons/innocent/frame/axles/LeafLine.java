package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * An axle on leaf springs seen from its right side: how each spring lies between its hanger and its shackle, and where
 * on it the axle is. Whatever its springs are made of and whatever the axle carries, it goes up and down the same way.
 */
public interface LeafLine {

    /** How far along the spring it is from its middle to its front eye. */
    double ahead();

    /** How far to its rear one. */
    double behind();

    /** How it lies, standing. */
    Bent standing();

    /** Where it stands on the axle. */
    Vec3 seat();

    /** Its front eye, in the frame's hanger. */
    Vec3 frontEye();

    /** Its rear one, in the shackle. */
    Vec3 rearEye();

    /** Where the shackle swings from. */
    Vec3 pivot();

    /** The damper's ends. */
    Vec3 damperTop();

    Vec3 damperFoot();

    /** The axle's own middle. */
    Vec3 middle();

    /** The middle of its right wheel. */
    Vec3 wheel();
}
