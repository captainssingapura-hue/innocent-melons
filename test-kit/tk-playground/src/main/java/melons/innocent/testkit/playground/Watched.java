package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.onfoot.Doing;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

/**
 * A figure watched along a lane from when it is set down, told after each step how it is going and where it is: how
 * the lane has come out so far. What it does once it has got over is nothing to the lane.
 */
public final class Watched {

    private final Lane lane;
    private boolean stood;
    private boolean fell;
    private boolean climbed;
    private boolean over;

    public Watched(final Lane lane) {
        this.lane = lane;
    }

    /** The lane it is watched along. */
    public Lane lane() {
        return lane;
    }

    /** A step taken: the figure going as {@code doing} says, its feet at {@code at}. */
    public void told(final Doing doing, final Vec3 at) {
        if (over) {
            return;
        }
        stood = stood || doing == Doing.ON_ITS_FEET;
        fell = fell || stood && doing == Doing.FALLING;
        climbed = climbed || doing == Doing.CLIMBING;
        over = stood && lane.over(new Spot(at.x(), at.y(), at.z()));
    }

    /** Whether it has got to the end. */
    public boolean over() {
        return over;
    }

    /** How it has come out, if it goes no further than it has. */
    public Outcome outcome() {
        if (fell) {
            return Outcome.FELL;
        }
        if (!over) {
            return Outcome.STOPPED;
        }
        return climbed ? Outcome.CLIMBED : Outcome.WALKED;
    }
}
