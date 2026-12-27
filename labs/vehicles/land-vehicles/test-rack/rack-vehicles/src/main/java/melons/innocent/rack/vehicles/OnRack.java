package melons.innocent.rack.vehicles;

import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Platform;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Stance;

/** A vehicle that can be stood on the rack: where it stands and may be held, its own parts, and what it weighs. */
public interface OnRack {

    /** Where its wheels stand and where it may be held. */
    Stance stance();

    /** Its parts and how they are joined. */
    Platform platform();

    /** It put together, its own ground at nought and its front axle at nought along. */
    Assembled assembled();

    /** What each of its wheels carries as it stands empty, and how its springs push back. */
    Weighed weighed();
}
