package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;
import java.util.List;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.offroad.Build;
import melons.innocent.core.offroad.FromSheet;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Solids;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Hold;

/**
 * Where a car is driven off the road, and how it is set down there.
 *
 * @param riding the road it begins on, and the car
 * @param around what is round it
 * @param below  what lies below any spot
 * @param along  how far along the road it begins, in metres
 * @param aside  how far to the right of the road's middle it begins, in metres; on the road, at nought
 */
record SetDown(CarRiding riding, Around around, Below below, double along, double aside) {

    private static final double CM = 100;
    /** How far over what is under it a car is set down, in metres; how high over it what that is is looked for. */
    private static final double OVER = 0.25;
    private static final double FROM = 1.5;
    /** How far under it that may be, in metres, and it still be set down there. */
    private static final double DEEPEST = 100;

    /** The car standing on the road where it begins. */
    Rough first() {
        final Frame frame = new Lying().frame(riding.read().sampled().at(along));
        final Build build = new FromSheet(riding.car().sheet()).build();
        if (aside == 0) {
            return set(build, frame.at().times(1 / CM), frame.turned());
        }
        // beside it the land may be far over or under it
        final Spot at = frame.outward(new Spot(aside * CM, 0, 0)).times(1 / CM);
        final Spot ahead = frame.turned().turned(new Spot(0, 0, 1));
        return set(build, new Spot(at.across(), below.under(at.across() * CM, at.along() * CM, (at.up() + DEEPEST)
                * CM) / CM + OVER, at.along()), upright(ahead));
    }

    private Turn upright(final Spot ahead) {
        return new Turn(new Spot(0, 1, 0), Math.atan2(ahead.across(), ahead.along()));
    }

    /** It as it is, set down upright where it is, heading as it heads; nowhere to stand there, where it began. */
    Rough upright(final Rough now) {
        final Spot at = now.nought();
        final double under = below.under(at.across() * CM, at.along() * CM, (now.moves().at().up() + FROM) * CM) / CM;
        if (now.moves().at().up() - under > DEEPEST) {
            return first();
        }
        return set(now.build(), new Spot(at.across(), under + OVER, at.along()), upright(now.ahead()));
    }

    private Rough set(final Build build, final Spot at, final Turn turned) {
        // what is round it is gathered before each tick, so nothing is yet
        return new Rough(build, at, turned, new Gravity().pull() / CM, new Solids(new Scene(), List.of(), List
                .of(), any -> new Hold(1, 1, 1, 0, 0, 0)));
    }
}
