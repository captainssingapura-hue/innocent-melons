package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Told;

/**
 * How steep the road is, as a drivetrain can tell that is only told how fast it goes: by how much less speed it gathers
 * than what it pulled should have given it. Braked, or all but standing, it cannot tell, and goes by what it last
 * reckoned.
 *
 * @param speed how fast it went when it last pulled, in metres a second
 * @param pull  how hard that was, a second each second
 * @param tells whether what came of it says anything of the hill
 * @param back  how hard the hill pulls it back, reckoned so far, a second each second; less than nought downhill
 */
public record Climbing(double speed, double pull, boolean tells, double back) {

    private static final double FALLS = 9.81;
    /** No road is steeper than would pull it back so hard; and how long it takes to make up its mind, in seconds. */
    private static final double MOST = 2.5;
    private static final double SETTLES = 0.5;
    /** Going slower than this, it cannot tell. */
    private static final double SLOW = 1;

    /** Nothing reckoned yet: level. */
    public Climbing() {
        this(0, 0, false, 0);
    }

    /** Going {@code now}, {@code seconds} after it last pulled. */
    Climbing seen(final double now, final double seconds) {
        if (!tells || now < SLOW) {
            return this;
        }
        final double less = Math.clamp(pull - (now - speed) / seconds, -MOST, MOST);
        return new Climbing(speed, pull, true, back + (less - back) * Math.min(1, seconds / SETTLES));
    }

    /** It pulling {@code hard} at {@code now}, told {@code told}. */
    Climbing given(final double now, final double hard, final Told told) {
        return new Climbing(now, hard, told.brake() <= 0 && told.handbrake() <= 0 && now >= SLOW, back);
    }

    /** How many metres the road rises in each metre it goes. */
    double slope() {
        return back / Math.sqrt(FALLS * FALLS - back * back);
    }
}
