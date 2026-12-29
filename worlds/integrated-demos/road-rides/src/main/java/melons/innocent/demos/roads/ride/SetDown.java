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
 * @param car    the car
 * @param from   where it begins and how it is turned there, in the world's centimetres
 * @param lies   whether it lies just so, as on a road; else it is stood on whatever is under or over that spot,
 *               leaning as that does
 * @param around what is round it
 * @param below  what lies below any spot
 */
record SetDown(CarOnRoad car, Frame from, boolean lies, Around around, Below below) {

    private static final double CM = 100;
    /** How far over what is under it a car is set down, in metres; how high over it what that is is looked for. */
    private static final double OVER = 0.25;
    private static final double FROM = 1.5;
    /** How far under it that may be, in metres, and it still be set down there. */
    private static final double DEEPEST = 100;
    /** How far to either side of its middle what it leans as is looked for, in metres. */
    private static final double BESIDE = 0.8;
    /** What leans further than this, as its cosine, is no ground to be stood on as it leans: the car is stood level. */
    private static final double STEEPEST = Math.cos(Math.toRadians(50));

    /** The car standing where it begins. */
    Rough first() {
        final Build build = new FromSheet(car.sheet()).build();
        final Spot at = from.at().times(1 / CM);
        if (lies) {
            return set(build, at, from.turned());
        }
        // the land may be far over or under where it is said to begin
        final Spot ahead = from.turned().turned(new Spot(0, 0, 1));
        return stood(build, at, ahead, at.up() + DEEPEST);
    }

    /** The car stood at a spot, heading {@code ahead}, on what is under there and not over {@code from}. */
    private Rough stood(final Build build, final Spot at, final Spot ahead, final double from) {
        final Turn heading = new Turn(new Spot(0, 1, 0), Math.atan2(ahead.across(), ahead.along()));
        final Spot on = new Spot(at.across(), under(at, from) + OVER, at.along());
        final Spot before = heading.turned(new Spot(0, 0, build.wheelbase() / 2));
        final Spot right = heading.turned(new Spot(BESIDE, 0, 0));
        final Spot faces = over(at, before, from).cross(over(at, right, from)).unit();
        if (faces.up() < STEEPEST || faces.up() > 1 - 1e-12) {
            return set(build, on, heading);
        }
        // tipped from upright the shortest way to how the ground faces, which leaves it heading as it did
        return set(build, on, heading.then(new Turn(new Spot(0, 1, 0).cross(faces).unit(), Math.acos(faces.up()))));
    }

    /** From what is under a spot so far behind {@code at} as {@code way} goes to what is under one so far ahead. */
    private Spot over(final Spot at, final Spot way, final double from) {
        return new Spot(2 * way.across(), under(at.plus(way), from) - under(at.minus(way), from), 2 * way.along());
    }

    private double under(final Spot at, final double from) {
        return below.under(at.across() * CM, at.along() * CM, from * CM) / CM;
    }

    /** It as it is, set down on its wheels where it is, heading as it heads; nowhere to stand there, where it began. */
    Rough upright(final Rough now) {
        final Spot at = now.nought();
        final double from = now.moves().at().up() + FROM;
        if (from - FROM - under(at, from) > DEEPEST) {
            return first();
        }
        return stood(now.build(), at, now.ahead(), from);
    }

    private Rough set(final Build build, final Spot at, final Turn turned) {
        // what is round it is gathered before each tick, so nothing is yet
        return new Rough(build, at, turned, new Gravity().pull() / CM, new Solids(new Scene(), List.of(), List
                .of(), any -> new Hold(1, 1, 1, 0, 0, 0)));
    }
}
