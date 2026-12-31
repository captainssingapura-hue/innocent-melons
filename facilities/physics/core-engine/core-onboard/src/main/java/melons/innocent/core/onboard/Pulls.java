package melons.innocent.core.onboard;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.FanJet;

import java.util.Optional;

/**
 * How hard an aeroplane's engines pull it with all of their power on, as its system reckons.
 *
 * @param watts how much power its propellers have
 * @param jets  what it has in place of those, if it has jets
 */
record Pulls(double watts, Optional<FanJet> jets) {

    /** How much of a propeller's power pulls. */
    private static final double SCREWS = 0.78;
    /** No slower than this, in metres a second, a propeller is reckoned by its power. */
    private static final double SLOW = 1;

    /** That of {@code craft}, moved {@code by} that. */
    Pulls(final Craft craft, final MovedBy.Winged by) {
        this(craft.watts(), by.jets());
    }

    /** In newtons, it going as {@code now}. */
    double all(final Readings now) {
        return jets.map(one -> new Jets(one).in(new Air(Air.USUAL * now.thin(), new Spot(0, 0, 0)), now.fast()).gives()
                * one.many() * one.newtons()).orElseGet(() -> SCREWS * watts / Math.max(SLOW, now.fast()));
    }
}
