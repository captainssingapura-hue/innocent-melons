package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;

/**
 * The cameras on a vehicle, each put where its own sheet has room for it: its driver's eyes; a dash-cam, by the middle
 * of its windscreen, or on its bars where it is ridden; a small camera on a short pole at its back, looking ahead
 * over it and going as it goes; and one held up behind it on a longer stick, always level, which looks any way.
 *
 * @param placing where the vehicle is drawn
 * @param eyes    its driver's eyes
 * @param ridden  whether whoever drives it sits on it, their helmet open to more than a windscreen shows
 * @param dash    where the dash-cam is, in the vehicle's own frame, in centimetres
 * @param tail    and the camera on its back; on the back of what it draws, in that one's own frame, if it draws any
 * @param held    and the one on a stick, from its middle of mass
 */
record Cameras(RoughPlacing placing, DriversEyes eyes, boolean ridden, Vec3 dash, Vec3 tail, Vec3 held) {

    private static final double CM = 100;
    /** How far a dash-cam is over its driver's eyes and ahead of them; or over the bars. */
    private static final double OVER = 10;
    private static final double AHEAD = 45;
    /** How far from the middle, on the side its driver is not: some windscreens have a post there. */
    private static final double ASIDE = 18;
    /** How far over the top of it and behind its back the others are. */
    private static final double POLE = 35;
    private static final double POLE_BEHIND = 40;
    private static final double STICK = 90;
    private static final double STICK_BEHIND = 130;
    /** How many degrees each sees from top to bottom, and how far under level it looks by itself. */
    private static final double DASH_SEES = 68;
    private static final double DASH_DOWN = 4;
    private static final double SEAT_SEES = 62;
    private static final double RIDER_SEES = 80;
    private static final double RIDER_DOWN = 14;
    /** How far down whoever flies looks, however far that is tipped: they keep their head up. */
    private static final double PILOT_DOWN = 8;
    private static final double WIDE = 74;
    private static final double WIDE_DOWN = 12;
    private static final double NEAR = 4;
    /** With something hanging so far under it, how much of that the one behind is lower, and further off. */
    private static final double LOWER = 0.45;
    private static final double FURTHER = 0.8;
    /** How far over whatever is below it a camera is kept. */
    private static final double CLEAR = 30;
    /** What the bars of whatever is ridden are called on its sheet. */
    private static final String BARS = "bars";

    /** Those of {@code car}. */
    Cameras(final Driveable car) {
        this(new RoughPlacing(car.wheels()), new Room(car));
    }

    private Cameras(final RoughPlacing placing, final Room room) {
        this(placing, room.car().eyes(), room.ridden(), room.dash(), room.tail(), room.held());
    }

    /** Where {@code car} has room for them. */
    private record Room(Driveable car) {

        private boolean ridden() {
            return car.sheet().blocks().stream().anyMatch(block -> block.sort() == Block.Sort.RIDER);
        }

        private Vec3 dash() {
            final Vec3 eyes = car.eyes().ahead();
            return car.sheet().blocks().stream().filter(block -> ridden() && block.name().equals(BARS)).findFirst().map(
                    Block::bounds).map(bars -> new Vec3(0, bars.most().up() + OVER, bars.most().along())).orElseGet(
                            () -> new Vec3(eyes.x() == 0 ? 0 : -Math.signum(eyes.x()) * ASIDE, eyes.y() + OVER, eyes
                                    .z() + AHEAD));
        }

        private Vec3 tail() {
            final Sheet last = car.trailing().map(one -> one.it().sheet()).orElse(car.sheet());
            return new Vec3(0, last.most().up() * CM + POLE, last.least().along() * CM - POLE_BEHIND);
        }

        private Vec3 held() {
            final double drawn = car.trailing().map(one -> -one.it().sheet().least().along()).orElse(0.0);
            final double half = (car.sheet().most().along() - car.sheet().least().along()) / 2 + drawn;
            return new Vec3(0, (car.sheet().most().up() - car.sheet().weight().high()) * CM + STICK, -half * CM
                    - STICK_BEHIND);
        }
    }

    /** What {@code it} is seen by, looked at as {@code how} says; kept over what is {@code below}. */
    Camera camera(final Looking how, final RoughShown it, final Vec3 head, final Below below) {
        return switch (how.view()) {
            case BEHIND -> behind(how.behind(), it, head, below);
            case SEAT -> ridden ? placing.seen(it, eyes.turned(how.round()), new DriversEyes(dash)
                    .looking(how.round(), how.down() + down(how, it)), RIDER_SEES) : placing.seen(it,
                            eyes.turned(how.round()), eyes.looking(how .round(), how.down()), SEAT_SEES);
            case DASH -> placing.seen(it, dash, new DriversEyes(dash).looking(0, DASH_DOWN), DASH_SEES);
            case TAIL -> over(placing.seen(it.behind().orElse(it), tail, new DriversEyes(tail).looking(how.round(),
                    how.down() + WIDE_DOWN), WIDE), below);
            case ROUND -> over(level(it, how), below);
        };
    }

    /** The one behind: lower and further off for what hangs under it, so that both are seen. */
    private Camera behind(final Chasing how, final RoughShown it, final Vec3 head, final Below below) {
        final double hangs = it.slung().filter(Loaded.Shown::on).map(one -> Math.max(0, it.middle().y() - one.at()
                .y())).orElse(0.0);
        return new Chasing(how.round(), how.down(), how.distance() + FURTHER * hangs).camera(head.minus(new Vec3(0,
                LOWER * hangs, 0)), it.heading(), below);
    }

    /** How far down whoever sits on it looks by themselves, in its own frame. */
    private double down(final Looking how, final RoughShown it) {
        return it.fans().isEmpty() ? RIDER_DOWN : PILOT_DOWN + it.nose() * Math.cos(Math.toRadians(how.round()));
    }

    /** The one on a stick: behind it as it heads and level, however it is turned. */
    private Camera level(final RoughShown it, final Looking how) {
        final double heads = Math.toRadians(it.heading());
        final Vec3 eye = it.middle().plus(new Vec3(Math.sin(heads) * held.z(), held.y(), Math.cos(heads) * held.z()));
        final Vec3 ahead = new DriversEyes(held).looking(it.heading() + how.round(), how.down() + WIDE_DOWN);
        final Vec3 right = new Vec3(0, 1, 0).cross(ahead).unit();
        return new Camera(eye, right, ahead.cross(right), ahead, WIDE, NEAR);
    }

    private Camera over(final Camera camera, final Below below) {
        final Vec3 eye = camera.eye();
        final double least = below.under(eye.x(), eye.z(), eye.y() + CLEAR) + CLEAR;
        return eye.y() >= least ? camera : new Camera(new Vec3(eye.x(), least, eye.z()), camera.right(), camera.up(),
                camera.ahead(), camera.fieldOfView(), camera.near());
    }
}
