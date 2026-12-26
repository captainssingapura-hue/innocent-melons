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
    private boolean down;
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
        if (settled()) {
            return;
        }
        stood = stood || doing == Doing.ON_ITS_FEET;
        fell = fell || stood && doing == Doing.FALLING;
        down = down || fell && doing == Doing.ON_ITS_FEET;
        climbed = climbed || doing == Doing.CLIMBING;
        over = stood && !fell && lane.over(new Spot(at.x(), at.y(), at.z()));
    }

    /** Whether it is settled: it has got to the end, or has fallen and come down. */
    public boolean settled() {
        return over || down;
    }

    /** How it has come out, if it goes no further than it has. */
    public Outcome outcome() {
        if (fell) {
            return down ? Outcome.FELL : Outcome.HUNG;
        }
        if (!over) {
            return Outcome.STOPPED;
        }
        return climbed ? Outcome.CLIMBED : Outcome.WALKED;
    }
}
