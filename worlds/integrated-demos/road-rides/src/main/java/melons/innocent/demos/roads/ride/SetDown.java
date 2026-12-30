package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;
import melons.innocent.core.free.Solids;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.offroad.Build;
import melons.innocent.core.offroad.Drawing;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Hold;
import melons.innocent.grounds.works.Course;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Where a car is driven off the road, and how it is set down there.
 *
 * @param car    the car
 * @param from   where it begins and how it is turned there, in the world's centimetres
 * @param lies   whether it lies just so, as on a road; else it is stood on whatever is under or over that spot,
 *               leaning as that does
 * @param around what is round it
 * @param below  what lies below any spot
 * @param wet    where there is water, which it is not set down in
 * @param courses the courses to be gone round there
 * @param crowns the trees there
 */
record SetDown(Driveable car, Frame from, boolean lies, Around around, Below below, Wet wet,
               List<Course> courses, Crowns crowns) {

    private static final double CM = 100;
    /** How far over what is under it a car is set down, in metres; how high over it what that is is looked for. */
    private static final double OVER = 0.25;
    private static final double FROM = 1.5;
    /** How far under it that may be, in metres, and it still be set down there. */
    private static final double DEEPEST = 100;
    /** How far off a drivable beginning is looked for, in metres. */
    private static final double FAR = 1_500;
    /** How far to either side of its middle what it leans as is looked for, in metres. */
    private static final double BESIDE = 0.8;
    /** What leans further than this, as its cosine, is no ground to be stood on as it leans: the car is stood level. */
    private static final double STEEPEST = Math.cos(Math.toRadians(50));

    /** Where there are no trees. */
    SetDown(final Driveable car, final Frame from, final boolean lies, final Around around, final Below below,
            final Wet wet, final List<Course> courses) {
        this(car, from, lies, around, below, wet, courses, (across, along) -> 0);
    }

    /** Where there is no water. */
    SetDown(final Driveable car, final Frame from, final boolean lies, final Around around, final Below below) {
        this(car, from, lies, around, below, (across, along) -> false, List.of());
    }

    /** What lies below any spot, the water that covers it if any does: what a camera is kept over. */
    Below seen() {
        return new OverWater(below, wet);
    }

    /** How high what stands at a spot reaches, in centimetres, its trees with it. */
    double tops(final double across, final double along, final double from) {
        final double high = seen().under(across, along, from);
        final double trees = crowns.over(across, along);
        return trees > 0 ? high + trees : high;
    }

    /** The same on the tyres that {@code controls} say. */
    SetDown on(final Controls controls) {
        return new SetDown(car, from, lies, around.on(controls), below, wet, courses, crowns);
    }

    /** The same with {@code other} in the car's place. */
    SetDown of(final Driveable other) {
        return new SetDown(other, from, lies, around, below, wet, courses, crowns);
    }

    /** {@code other} begun at {@code there} instead, on whatever is there. */
    SetDown at(final Driveable other, final Frame there) {
        return new SetDown(other, there, false, around, below, wet, courses, crowns);
    }

    /**
     * Beginning on the nearest spot to where this begins that it can be driven on from, looked for as far as a
     * walk's beginning in the air may be from any: this, where there is none.
     */
    SetDown drivable() {
        final Build build = build();
        final Spot ahead = from.turned().turned(new Spot(0, 0, 1));
        final Rough here = stood(build, from.at().times(1 / CM), ahead, from.at().up() / CM + FROM);
        return new Nearest(this, FAR).to(here, build).map(there -> new SetDown(car, new Frame(there.nought().times(CM),
                there.moves().turned()), true, around, below, wet, courses, crowns)).orElse(this);
    }

    /**
     * {@code now} set down on the nearest spot to where it is that it can be driven on from, heading as it heads; where
     * it began, where there is none near. A parked aeroplane, at the end of the nearest strip, if that is free.
     */
    Rough nearest(final Rough now) {
        final Build build = build();
        return car.lines(now.nought()).map(end -> stood(build, end.at().times(1 / CM), end.turned().turned(new Spot(0,
                0, 1)), end.at().up() / CM + FROM)).flatMap(there -> new Nearest(this).here(there, build)).or(() ->
                        new Nearest(this).to(now, build)).orElseGet(this::first);
    }

    /** The car in {@code other}'s place, where it has room there; else on the nearest spot it can be driven from. */
    Rough instead(final Rough other) {
        return new Nearest(this).here(other, build()).orElseGet(() -> nearest(other));
    }

    /**
     * One of {@code build} stood at a spot {@code off} metres from where it was, as {@link #stood} has it: what is
     * there may be as much higher or lower than {@code middle}. Nothing, where nothing is under it.
     */
    Optional<Rough> standing(final Build build, final Spot at, final Spot ahead, final double middle,
                             final double off) {
        final double from = middle + off + FROM;
        return from - FROM - under(at, from) > DEEPEST + 2 * off ? Optional.empty() : Optional.of(stood(build, at,
                ahead, from));
    }

    /** How high what is under a spot and not over {@code from} is; nothing, where that is as good as nothing. */
    OptionalDouble high(final Spot at, final double from) {
        final double high = under(at, from);
        return from - FROM - high > DEEPEST ? OptionalDouble.empty() : OptionalDouble.of(high);
    }

    /** How far over what is under it it is set down. */
    double dropped() {
        return OVER;
    }

    /** The car standing where it begins. */
    Rough first() {
        final Build build = build();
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
        // what leans stands upright, whatever falls away beside it
        final Spot beside = build.leaning().isPresent() ? right : over(at, right, from);
        final Spot faces = over(at, before, from).cross(beside).unit();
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
        final Rough set = new Rough(build, at, turned, new Gravity().pull() / CM, new Solids(new Scene(), List.of(),
                List .of(), any -> new Hold(1, 1, 1, 0, 0, 0)));
        final Rough driven = car.drivetrain().map(set::through).orElse(set);
        return car.trailing().map(Trailing::drawing).map(drawing -> behind(driven, drawing)).orElse(driven);
    }

    /** What the engine goes by of the car, with whatever it draws bearing on it. */
    private Build build() {
        return car.trailing().map(one -> one.drawing().ahead()).orElseGet(car::stands);
    }

    /**
     * {@code ahead} drawing what it draws, straight behind it and turned up or down as far as what is under that one's
     * wheels wants, twice over, for it reaches another spot turned otherwise.
     */
    private Rough behind(final Rough ahead, final Drawing drawing) {
        Rough set = drawing.drawn(ahead, ahead.moves().turned());
        final double back = drawing.behind().corners().stream().mapToDouble(corner -> corner.at().along()).average()
                .orElseThrow() + drawing.behind().middle().along();
        for (int time = 0; time < 2; time++) {
            final Rough it = set.behind().orElseThrow().it();
            final Spot wheels = it.nought().plus(it.moves().turned().turned(new Spot(0, 0, back)));
            final double high = under(wheels, ahead.moves().at().up() + FROM) + OVER;
            if (Math.abs(high - wheels.up()) > -back / 2) {
                return set;
            }
            final double up = Math.atan2(high - wheels.up(), -back);
            set = drawing.drawn(ahead, new Turn(new Spot(1, 0, 0), up).then(it.moves().turned()));
        }
        return set;
    }
}
