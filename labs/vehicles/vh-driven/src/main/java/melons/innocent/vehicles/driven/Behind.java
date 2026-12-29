package melons.innocent.vehicles.driven;

import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Load;
import melons.innocent.powertrain.mocks.MockUnit;

/**
 * An engine and its gears in one vehicle, as far as its driven wheels: what does not change as it is driven.
 *
 * @param ahead   it going ahead, turning whatever load
 * @param back    it going back
 * @param last    how many times its gearbox's last shaft turns to the wheels' once
 * @param wheel   how large those are, in metres from middle to rim
 * @param passes  how much of what goes into the gearbox comes out at the wheels, a share of one
 * @param fastest how fast it is let go, in metres a second; without end, where nothing stops it
 * @param hardest how hard its driver lets it push at the most, in newtons, as whoever rides on two wheels does, who
 *                would else go over backward; without end, where it may do all it can
 */
public record Behind(HaulStand ahead, HaulStand back, double last, double wheel, double passes, double fastest,
                     double hardest) {

    public Behind {
        if (!(last > 0 && wheel > 0 && passes > 0 && passes <= 1 && fastest > 0 && hardest > 0)) {
            throw new IllegalArgumentException("wheels that are turned: " + last + ", " + wheel + ", " + passes);
        }
    }

    /** One that stands in for what is not made yet. */
    public Behind(final MockUnit unit, final double wheel, final double fastest, final double hardest) {
        this(unit.ahead(new Rim()), unit.back(new Rim()), unit.gears().last(), wheel, unit.gears().passes(), fastest,
                hardest);
    }

    /** It turning {@code load}, going back or not. */
    HaulStand turning(final Load load, final boolean backward) {
        final HaulStand by = backward ? back : ahead;
        return new HaulStand(by.motor(), by.brake(), by.gears(), by.shifting(), load);
    }
}
