package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.gearing.Gears;
import melons.innocent.powertrain.gearing.Shifting;

import java.util.Optional;

/**
 * The sheet of all that is between an engine and the wheels it turns: a gearbox, and the gear at the wheels.
 *
 * @param title    what it is called
 * @param gears    the gears ahead, and how it goes from one to the next
 * @param shifting when it changes, where that is not as a car's does
 * @param back     its gear for going back: how many times its first shaft turns to its last's once
 * @param last     how many times its last shaft turns to the wheels' once
 * @param passes   how much of what goes into it comes out at the wheels, a share of one
 */
public record GearSheet(String title, Gears gears, Optional<Shifting> shifting, double back, double last,
                        double passes) {

    public GearSheet {
        if (!(back > 0 && last > 0 && passes > 0 && passes <= 1)) {
            throw new IllegalArgumentException(title + ": gears that turn something: " + back + ", " + last);
        }
    }

    /** One that changes when a car's does. */
    public GearSheet(final String title, final Gears gears, final double back, final double last, final double passes) {
        this(title, gears, Optional.empty(), back, last, passes);
    }
}
