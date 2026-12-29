package melons.innocent.core.vehicles;

import java.util.List;

/**
 * How heavy a vehicle is and how high its middle of mass, ready to go with whoever drives it, and with all it may
 * carry: in kilograms and metres.
 *
 * @param mass      how heavy it is with nothing on it but its driver
 * @param high      how high its middle of mass is then
 * @param laden     how heavy it may be, laden
 * @param ladenHigh and how high its middle is then
 * @param lumps     what in it is heavy for its size, each where it is; the rest is taken as spread through all of it
 */
public record Weight(double mass, double high, double laden, double ladenHigh, List<Lump> lumps) {

    public Weight {
        lumps = List.copyOf(lumps);
        if (!(mass > 0 && high > 0 && laden >= mass && ladenHigh > 0)) {
            throw new IllegalArgumentException("a vehicle weighs something, and no less laden: " + mass + ", " + high
                    + ", " + laden + ", " + ladenHigh);
        }
        if (lumps.stream().mapToDouble(Lump::mass).sum() >= mass) {
            throw new IllegalArgumentException("what is in a vehicle weighs less than all of it: " + lumps);
        }
    }

    /** Of a vehicle none of which is said to be heavier than the rest. */
    public Weight(final double mass, final double high, final double laden, final double ladenHigh) {
        this(mass, high, laden, ladenHigh, List.of());
    }

    /** The same with {@code others} in it. */
    public Weight with(final List<Lump> others) {
        return new Weight(mass, high, laden, ladenHigh, others);
    }
}
