package melons.innocent.core.onboard;

import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Sprung;
import melons.innocent.core.motion.Spot;

/** How an aeroplane stands on its wheels. */
record Stance(Craft craft) {

    /** How far its nose is up, in radians; nought, of one that has none. */
    double pitch() {
        return craft.legs().isEmpty() ? 0 : Math.asin(craft.standing().turned().turned(new Spot(0, 0, 1)).up());
    }

    /** How far before the rest the wheel is that the pedals steer; behind them, less than nothing. */
    double wheels() {
        return along(true) - along(false);
    }

    private double along(final boolean steers) {
        return craft.legs().stream().map(Sprung::leg).filter(leg -> leg.steers() == steers).mapToDouble(leg -> leg.at()
                .along()).average().orElse(0);
    }
}
