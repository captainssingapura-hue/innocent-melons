package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Chasing;

import java.util.Optional;

/**
 * How a vehicle is looked at, as one step leaves it, which a run kept and played again has the same: from where, and
 * turned how far from the way that looks by itself. V takes the next view. The mouse turns the driver's head and the
 * 360 camera, and the arrows those and the camera on the back, on its mount; a dash-cam looks ahead and nowhere else. C
 * has it look ahead again.
 *
 * @param view   from where
 * @param behind the camera following it
 * @param round  how far to the right of ahead it looks, in degrees
 * @param down   how far further down
 */
record Looking(View view, Chasing behind, double round, double down) {

    /** How far down the camera behind looks to begin with. */
    private static final double DOWN = 10;
    /** How fast the arrows turn it, in degrees a second. */
    private static final double TURNS = 90;
    /** How far a driver looks round either way, with their shoulders; how far down and up any looks. */
    private static final double SHOULDER = 160;
    private static final double LOWEST = 75;
    private static final double HIGHEST = 60;
    /** What a step tells of another view, its number after it. */
    private static final String VIEW = "VIEW-";

    /** {@code car} as it is seen to begin with. */
    Looking(final Driveable car) {
        this(View.BEHIND, new Chasing(0, DOWN, car.followed()), 0, 0);
    }

    /** The same view of {@code other}. */
    Looking of(final Driveable other) {
        return new Looking(view, new Looking(other).behind, 0, 0);
    }

    /** It {@code seconds} on, told {@code step}. */
    Looking stepped(final Step step, final double seconds) {
        final Optional<View> asked = step.pressed().stream().filter(key -> key.startsWith(VIEW)).map(key ->
                View.values()[Integer.parseInt(key.substring(VIEW.length()))]).findFirst();
        final View to = asked.orElse(step.pressed().contains("V") ? view.next() : view);
        final boolean ahead = to != view || step.behind() || step.pressed().contains("C");
        final int across = held(step, "RIGHT") - held(step, "LEFT");
        final Chasing follows = view != View.BEHIND && to == view ? behind : behind.stepped(new Step(step.held(), step
                .pressed(), step.turn(), step.tilt(), false, across, step.scrolled(), ahead), seconds);
        if (ahead || to == View.BEHIND || to == View.DASH) {
            return new Looking(to, follows, 0, 0);
        }
        final boolean mouse = to != View.TAIL;
        final double turned = round + across * TURNS * seconds + (mouse ? step.turn() : 0);
        final double tilted = down + (held(step, "DOWN") - held(step, "UP")) * TURNS / 2 * seconds - (mouse ? step
                .tilt() : 0);
        return new Looking(to, follows, to == View.SEAT ? Math.clamp(turned, -SHOULDER, SHOULDER) : turned, Math.clamp(
                tilted, -HIGHEST, LOWEST));
    }

    private int held(final Step step, final String key) {
        return step.held().contains(key) ? 1 : 0;
    }

    /** Between {@code before} and this, {@code blend} of the way on; this, where the one before was another view. */
    Looking between(final Looking before, final double blend) {
        return before.view != view ? this : new Looking(view, behind.between(before.behind, blend), before.round
                + (round - before.round) * blend, before.down + (down - before.down) * blend);
    }
}
