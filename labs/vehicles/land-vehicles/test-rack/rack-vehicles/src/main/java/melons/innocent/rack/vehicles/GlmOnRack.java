package melons.innocent.rack.vehicles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.Stops;
import melons.innocent.glm.model.GlmPlatform;
import melons.innocent.glm.model.Proportions;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Platform;
import melons.innocent.rack.loads.Axle;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stance;

import java.util.List;

/**
 * The GLM's large SUV on the rack: on its four wheels, and held under its sills, where a jack goes. It has no frame, so
 * the stands go flat under them.
 */
public record GlmOnRack() implements OnRack {

    /** Where stands go under its sills: how far out, how far behind the front axle and ahead of the rear, how high. */
    private static final double OUT = 78;
    private static final double IN = 95;
    private static final double UP = 21;
    /**
     * Its weight and its springs as its ride has them: 2.1 t, 53 in a hundred of it in front, its middle 72 cm up, 380
     * and 420 newtons at a wheel to the centimetre, and bars of 70 and 35 kN m to the radian.
     */
    private static final double MASS = 2_100;
    private static final double SHARE = 0.53;
    private static final double HIGH = 72;
    private static final double FRONT_SPRING = 380;
    private static final double REAR_SPRING = 420;
    private static final double FRONT_BAR = 70_000;
    private static final double REAR_BAR = 35_000;
    private static final double WHEEL = 50;
    private static final double TYRE = 2_800;
    private static final Stops STOPS = new Stops(8, 11);

    @Override
    public Stance stance() {
        final Proportions car = new Proportions();
        final double wide = car.wheel().wide();
        return new Stance("The GLM", List.of(new Foot("front", car.halfTrack(), 0, car.tyre(), wide),
                new Foot("rear", car.halfTrack(), car.back(), car.tyre(), wide)),
                List.of(new Hold("front", OUT, -IN, UP, 0), new Hold("rear", OUT, car.back() + IN, UP, 0)));
    }

    /** Its springs as so stiff at the wheel, not yet as its own air springs and links have them. */
    @Override
    public Weighed weighed() {
        final Proportions car = new Proportions();
        return new Weighed(List.of(
                new Axle(car.halfTrack(), 0, MASS * SHARE / 2, WHEEL, TYRE, n -> sprung(n, FRONT_SPRING, FRONT_BAR)),
                new Axle(car.halfTrack(), car.back(), MASS * (1 - SHARE) / 2, WHEEL, TYRE,
                        n -> sprung(n, REAR_SPRING, REAR_BAR))), HIGH);
    }

    private Springing sprung(final double standing, final double spring, final double bar) {
        // so many newton metres to the radian, as newtons at each wheel to the centimetre between the two
        final double across = 2 * new Proportions().halfTrack() / 100;
        final double twist = bar / (across * across) / 100;
        return (left, right) -> new Springing.Pushed(
                standing + spring * left + STOPS.push(left) - twist * (right - left),
                standing + spring * right + STOPS.push(right) + twist * (right - left));
    }

    @Override
    public Platform platform() {
        return new GlmPlatform().platform();
    }

    @Override
    public Assembled assembled() {
        return new Assembly(platform()).assembled();
    }
}
