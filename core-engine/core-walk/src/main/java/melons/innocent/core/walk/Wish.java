package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Event;

/**
 * What a walker is asked at a tick, as one value: the same whoever asks, keys, a script, a kept run or another
 * player. Keys are turned into it outside the core; no engine ever sees a key.
 *
 * @param ahead how much ahead, from all the way back at -1 to all the way ahead at 1
 * @param aside how much aside, from all the way left at -1 to all the way right at 1
 * @param turn  how far to turn in this tick, in degrees, toward the right
 * @param run   whether it is to run; flying, whether its jets go at their gear's pace or a quarter of it
 * @param jump  whether a jump is being asked: while it is, the walker gathers itself; when it is asked no
 *              longer, it leaps, with as much as it gathered
 * @param fly   whether its jets are to be turned on, where they are off, or off, where they are on
 * @param lift  flying, how much to climb, from sinking all it can at -1 to climbing all it can at 1
 * @param shift how many gears up its jets are to go, or down where fewer than none
 */
public record Wish(double ahead, double aside, double turn, boolean run, boolean jump, boolean fly, double lift,
                   int shift) implements Event<Walker> {

    /** How much slower backing up is than going ahead, and stepping aside. */
    private static final double BACK = 0.5;
    private static final double ASIDE = 0.75;

    /** Asked so on its feet, and nothing of its jets. */
    public Wish(final double ahead, final double aside, final double turn, final boolean run, final boolean jump) {
        this(ahead, aside, turn, run, jump, false, 0, 0);
    }

    /** Nothing asked. */
    public Wish() {
        this(0, 0, 0, false, false);
    }

    /** Whether it asks to go anywhere. */
    public boolean going() {
        return ahead != 0 || aside != 0;
    }

    /**
     * How {@code walker}, facing {@code yaw} degrees, is asked to go over what it stands on: ahead at its pace,
     * backing up at half of it, aside at three quarters.
     */
    public Spot wanted(final Walker walker, final double yaw) {
        final double top = run ? walker.runs() : walker.walks();
        return heading(yaw, ahead * top * (ahead < 0 ? BACK : 1), aside * top * ASIDE);
    }

    /** A way over the ground: so much ahead and so much to the right, facing {@code yaw} degrees. */
    public Spot heading(final double yaw, final double forward, final double right) {
        final double way = Math.toRadians(yaw);
        return new Spot(Math.sin(way), 0, Math.cos(way)).times(forward)
                .plus(new Spot(Math.cos(way), 0, -Math.sin(way)).times(right));
    }
}
