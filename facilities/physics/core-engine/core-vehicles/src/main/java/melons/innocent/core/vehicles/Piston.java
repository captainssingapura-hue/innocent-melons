package melons.innocent.core.vehicles;

/**
 * An engine with pistons that turns a propeller straight, as fast as itself. In watts and kilograms.
 *
 * @param watts how much it gives at the most
 * @param fuel  how much fuel there is
 */
public record Piston(double watts, double fuel) implements Fed {

    public Piston {
        if (!(watts > 0 && fuel >= 0)) {
            throw new IllegalArgumentException("an engine gives some power: " + watts + ", " + fuel);
        }
    }

    @Override
    public double limit() {
        return watts;
    }
}
