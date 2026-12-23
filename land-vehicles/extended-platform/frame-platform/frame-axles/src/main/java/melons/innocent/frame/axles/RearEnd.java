package melons.innocent.frame.axles;

import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Platform;

import java.util.List;

/** A rear axle of whichever kind, with all that stands it under a frame. */
public interface RearEnd {

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    List<Connection> joined(Platform frame);
}
