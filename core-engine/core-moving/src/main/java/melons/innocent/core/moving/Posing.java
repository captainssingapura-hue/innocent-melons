package melons.innocent.core.moving;

import melons.innocent.core.scene.State;

/**
 * The state of a thing whose parts move: whatever its motion keeps of it, and the pose that comes to, which is all that
 * the thing itself reads.
 */
public interface Posing extends State {

    /** How far each part has moved. */
    Pose pose();
}
