package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.driving.Easing;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.four.Gripped;

/**
 * The keys made into what the car's engine is told, the layer before it, as the motorcycle's are: W the throttle and
 * S the brake, each opened as it is held and let go as it is not; A and D turning it left and right, a key held
 * asking a bend that pulls so much across at the speed it goes ({@link Steering}, with the car's figures), the car
 * told that as a share of the most it may now pull across to that side; Space the handbrake; E and Q a gear up and
 * down, once a press; R setting it on the road's middle, facing along it. What it has come to a step on.
 *
 * @param throttle how far the throttle is open
 * @param brake    how far down the brake pedal is
 * @param braked   how far on that has the brakes, no harder than leaves its tyres its turn ({@link BrakesInTurn})
 * @param steer    how far it is told to turn, of all it may, to the right as it is more
 * @param hand     whether the handbrake is held
 * @param gear     a gear asked this step
 * @param recovers whether it is to be set on the road's middle this step
 * @param turned   how far the keys have it turned, to the right as it is more
 */
record CarKeys(double throttle, double brake, double braked, double steer, boolean hand, int gear,
               boolean recovers, double turned) {

    /** Under this speed, in metres a second, its wheels are turned as if it went this fast. */
    private static final double SLOWEST = 0.3;

    CarKeys() {
        this(0, 0, 0, 0, false, 0, false, 0);
    }

    /** What they come to a step of {@code seconds} on, as {@code step} has them, the car being as {@code now}. */
    CarKeys stepped(final Step step, final double seconds, final Gripped now) {
        final Easing pedals = new Easing(3, 5);
        int gear = 0;
        boolean recovers = false;
        for (final String pressed : step.pressed()) {
            gear = pressed.equals("E") ? 1 : pressed.equals("Q") ? -1 : gear;
            recovers = recovers || pressed.equals("R");
        }
        final Steering steering = now.car().steering();
        final double turned = steering.turned(this.turned, step.held().contains("A"), step.held().contains("D"),
                now.speed(), seconds);
        final double steer = steering.across(turned, now.speed(), now.most(true) / now.pull(), now.most(false)
                / now.pull());
        final double pedal = pedals.eased(brake, step.held().contains("S"), seconds);
        final double braked = new BrakesInTurn(now.car(), now.pull()).on(pedal, Math.abs(steer) * now.most(steer > 0));
        return new CarKeys(pedals.eased(throttle, step.held().contains("W"), seconds), pedal, braked, steer,
                step.held().contains("SPACE"), gear, recovers, turned);
    }

    /**
     * How far the front wheels are turned for it, the car being as {@code now}, in degrees to the right: that share of
     * their lock at a crawl, and as it goes faster no further than makes the pull across that is asked.
     */
    double pointed(final Gripped now) {
        final double speed = Math.max(now.speed(), SLOWEST);
        final double asked = Math.abs(turned) * now.car().steering().asks(speed) * now.pull();
        return Math.toDegrees(Math.copySign(Math.min(Math.abs(steer) * now.car().lock(), Math.atan(asked * now.car()
                .wheelbase() / (speed * speed))), turned));
    }

    /** {@code now}, or where it is to be, on the road's middle, if that is asked. */
    Gripped set(final Gripped now) {
        return recovers ? now.recovered() : now;
    }

    /** What the engine is told. */
    Told told() {
        return new Told(throttle, braked, steer, hand ? 1 : 0, gear);
    }
}
