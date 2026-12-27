package melons.innocent.powertrain.diesel;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.BrakeRocker;
import melons.innocent.powertrain.parts.BrakeSolenoid;
import melons.innocent.powertrain.parts.RockerSpacer;
import melons.innocent.powertrain.parts.SpringBar;
import melons.innocent.powertrain.parts.Stepped;
import melons.innocent.powertrain.parts.ValveSpring;

/**
 * What a diesel's brake is made to, in centimetres. Beside each exhaust rocker, toward the engine's rear, is one of the
 * brake's, over the rear one of the two valves, worked by a lobe of its own; with the brake off it comes nowhere near
 * that valve.
 *
 * @param times  when a lobe pushes its rocker, and how far that goes down over the valve
 * @param gap    how far its piston is over the pin with the brake off
 * @param stroke how far oil pushes that out
 * @param lobe   how wide a lobe is
 * @param rocker its rocker
 * @param foot   how far the piston's foot stands out of its cup with the brake off
 * @param piston its piston, from its foot up
 * @param screw  the screw that stops that, from its lower end up
 * @param set    how far down in the cup's top that goes
 * @param pin    what stands on the valve and comes through the bridge, from its shoulder up
 * @param bore   how far round the hole for that is
 * @param spring what keeps the rocker on its lobe
 * @param bar    what that pushes against
 * @param post   how far out the bar's posts are, and how far in from there the bar is
 * @param ring   what is between the two rockers
 * @param sleeve what is between the exhaust rocker and the next cap
 * @param valve  what lets the oil to half of them
 */
public record BrakeFigures(ValveTimes times, double gap, double stroke, double lobe, BrakeRocker rocker, double foot,
                           Stepped piston, Stepped screw, double set, Stepped pin, double bore, ValveSpring spring,
                           SpringBar bar, Spot post, RockerSpacer ring, RockerSpacer sleeve, BrakeSolenoid valve) {

    /** How far a lobe has pushed a rocker's nose down, {@code since} degrees after its cylinder fired. */
    double pushed(final double since) {
        return times.lift(since);
    }

    /** How far that has opened the valve under it, with the brake on. */
    public double opened(final double since) {
        return Math.max(0, times.lift(since) - (gap - stroke));
    }
}
