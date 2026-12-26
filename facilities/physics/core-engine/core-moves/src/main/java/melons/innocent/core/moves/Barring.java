package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/** A thing as it may be in a figure's way, whatever it is and however it knows. */
public interface Barring {

    /**
     * Whether any of it is in the way of {@code box}, a part of a body standing at {@code feet} that steps up so
     * much: whatever of it is in there, but what is no higher than a step over the feet and as much more as a surface
     * rising by {@code rises} for a run may have risen by where it is: nothing, for one in the air. So what supplies a
     * surface never bars whoever goes along it.
     */
    boolean bars(Bounds box, Spot feet, double steps, double rises);
}
