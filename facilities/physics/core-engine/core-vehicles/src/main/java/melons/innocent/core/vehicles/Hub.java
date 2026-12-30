package melons.innocent.core.vehicles;

/**
 * What the blades of a rotor that can be tilted any way are held by, in newton metres, radians and seconds.
 *
 * @param tilts how far the disc they go round in is tilted against the shaft at the most
 * @param stiff how hard it turns the aircraft after it for each radian of that, beside what the rotor's pull does
 * @param lags  how far the disc hangs back, in radians, for each radian a second the aircraft is turned
 * @param blows how far it is blown back, for each share of its tips' speed the air comes at it from the side with
 */
public record Hub(double tilts, double stiff, double lags, double blows) {

    public Hub {
        if (!(tilts > 0 && tilts < 1 && stiff >= 0 && lags >= 0 && blows >= 0)) {
            throw new IllegalArgumentException("a disc is tilted some way, and steadies what it lifts: " + tilts + ", "
                    + stiff + ", " + lags + ", " + blows);
        }
    }
}
