package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.driving.Easing;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balanced;

/**
 * The keys made into what a driving engine is told, the layer before it: W the throttle and S the brake, each opened
 * as it is held and let go as it is not; A and D turning it left and right; Space the back brake; E and Q a gear up
 * and down, once a press; T the rider taking it or giving it back; R setting it on the road's middle, facing along it.
 * What it has come to a step on.
 *
 * <p>A and D steer it unless said ({@link Steering}): a key held asks a bend that pulls so much across at the speed it
 * goes, and the machine is told the lean that balances it. With {@code -Dride.control=lean} they ask the lean itself,
 * all it may lean with a key held, as they did at first; a ride kept so is played back so.
 *
 * @param throttle how far the throttle is open
 * @param brake    how far the brake is on
 * @param steer    how far it is told to lean, of all it may, to the right as it is more
 * @param back     whether the back brake is held
 * @param gear     a gear asked this step
 * @param self     whether the rider rides it by itself
 * @param recovers whether it is to be set on the road's middle this step
 * @param turned   how far the keys have it turned, where they steer it, to the right as it is more
 */
record Keys(double throttle, double brake, double steer, boolean back, int gear, boolean self, boolean recovers,
            double turned) {

    Keys(final double throttle, final double brake, final double steer, final boolean back, final int gear,
         final boolean self, final boolean recovers) {
        this(throttle, brake, steer, back, gear, self, recovers, 0);
    }

    Keys() {
        this(0, 0, 0, false, 0, System.getProperty("ride.rider", "false").equals("true"), false);
    }

    /** What they come to a step of {@code seconds} on, as {@code step} has them, the machine being as {@code now}. */
    Keys stepped(final Step step, final double seconds, final Balanced now) {
        final Easing pedals = new Easing(3, 5);
        int gear = 0;
        boolean self = this.self;
        boolean recovers = false;
        for (final String pressed : step.pressed()) {
            gear = pressed.equals("E") ? 1 : pressed.equals("Q") ? -1 : gear;
            self = pressed.equals("T") != self;
            recovers = recovers || pressed.equals("R");
        }
        final boolean left = step.held().contains("A");
        final boolean right = step.held().contains("D");
        final boolean leans = System.getProperty("ride.control", "steer").equals("lean");
        final double turned = leans ? 0 : new Steering().turned(this.turned, left, right, now.speed(), seconds);
        return new Keys(pedals.eased(throttle, step.held().contains("W"), seconds), pedals.eased(brake, step.held()
                .contains("S"), seconds), leans ? new Easing().eased(steer, left, right, seconds) : told(turned, now),
                step.held().contains("SPACE"), gear, self, recovers, turned);
    }

    /** What the machine as {@code now} is told to lean to, of all it may, with the keys having it {@code turned}. */
    private double told(final double turned, final Balanced now) {
        final double most = now.bike().most(now.speed(), now.facts().gravity().pull() / 100);
        return new Steering().told(turned, now.speed(), most, Math.atan(now.lie().tilt()));
    }

    /** What the engine is told. */
    Told told() {
        return new Told(throttle, brake, steer, back ? 1 : 0, gear);
    }
}
