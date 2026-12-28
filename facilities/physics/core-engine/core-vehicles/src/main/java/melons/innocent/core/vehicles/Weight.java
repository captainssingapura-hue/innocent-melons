package melons.innocent.core.vehicles;

/**
 * How heavy a vehicle is and how high its middle of mass, ready to go with whoever drives it, and with all it may
 * carry: in kilograms and metres.
 *
 * @param mass      how heavy it is with nothing on it but its driver
 * @param high      how high its middle of mass is then
 * @param laden     how heavy it may be, laden
 * @param ladenHigh and how high its middle is then
 */
public record Weight(double mass, double high, double laden, double ladenHigh) {

    public Weight {
        if (!(mass > 0 && high > 0 && laden >= mass && ladenHigh > 0)) {
            throw new IllegalArgumentException("a vehicle weighs something, and no less laden: " + mass + ", " + high
                    + ", " + laden + ", " + ladenHigh);
        }
    }
}
