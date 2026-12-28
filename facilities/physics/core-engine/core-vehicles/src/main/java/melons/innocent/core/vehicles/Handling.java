package melons.innocent.core.vehicles;

/**
 * How a vehicle on wheels takes to the road, in metres, seconds and shares.
 *
 * @param grip        how much its tyres hold, sideways or along, as a share of what each carries at its usual load
 * @param sensitivity how much less they hold per unit of load the more they carry
 * @param bias        how much of the braking its front wheels do, as a share
 * @param stops       how hard its brakes full on would stop it, given grip, a second each second
 * @param damped      how well its body is damped, one being just enough never to overshoot
 * @param balanced    the speed under which it is steered as its wheels point and not by its forces at all
 * @param steered     and the speed over which it goes by its forces alone
 * @param lag         how long its turning takes to follow its steering
 */
public record Handling(double grip, double sensitivity, double bias, double stops, double damped, double balanced,
                       double steered, double lag) {

    public Handling {
        if (!(grip > 0 && sensitivity >= 0 && sensitivity < 1 && bias >= 0 && bias <= 1 && stops > 0 && damped > 0
                && balanced >= 0 && steered > balanced && lag > 0)) {
            throw new IllegalArgumentException("a vehicle grips, stops and follows its steering: " + grip + ", " + stops
                    + ", " + lag);
        }
    }

    /** One that grips and stops so, the rest as a car's usually is. */
    public Handling(final double grip, final double stops) {
        this(grip, 0.12, 0.65, stops, 0.6, 2, 6, 0.15);
    }
}
