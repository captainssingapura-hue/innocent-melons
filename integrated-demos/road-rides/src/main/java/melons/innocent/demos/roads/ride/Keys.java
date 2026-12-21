package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.driving.Easing;
import melons.innocent.core.driving.Told;

/**
 * The keys made into what a driving engine is told, the layer before it: W the throttle and S the brake, each opened
 * as it is held and let go as it is not; A and D leaning it left and right, eased; Space the back brake; E and Q a gear
 * up and down, once a press; T the rider taking it or giving it back; R setting it on the road's middle, facing along
 * it. What it has come to a step on.
 *
 * @param throttle how far the throttle is open
 * @param brake    how far the brake is on
 * @param steer    how far it is asked to lean, to the right as it is more
 * @param back     whether the back brake is held
 * @param gear     a gear asked this step
 * @param self     whether the rider rides it by itself
 * @param recovers whether it is to be set on the road's middle this step
 */
record Keys(double throttle, double brake, double steer, boolean back, int gear, boolean self, boolean recovers) {

    Keys() {
        this(0, 0, 0, false, 0, System.getProperty("ride.rider", "false").equals("true"), false);
    }

    /** What they come to a step of {@code seconds} on, as {@code step} has them. */
    Keys stepped(final Step step, final double seconds) {
        final Easing pedals = new Easing(3, 5);
        int gear = 0;
        boolean self = this.self;
        boolean recovers = false;
        for (final String pressed : step.pressed()) {
            gear = pressed.equals("E") ? 1 : pressed.equals("Q") ? -1 : gear;
            self = pressed.equals("T") != self;
            recovers = recovers || pressed.equals("R");
        }
        return new Keys(pedals.eased(throttle, step.held().contains("W"), seconds), pedals.eased(brake, step.held()
                .contains("S"), seconds), new Easing().eased(steer, step.held().contains("A"), step.held().contains(
                        "D"), seconds), step.held().contains("SPACE"), gear, self, recovers);
    }

    /** What the engine is told. */
    Told told() {
        return new Told(throttle, brake, steer, back ? 1 : 0, gear);
    }
}
