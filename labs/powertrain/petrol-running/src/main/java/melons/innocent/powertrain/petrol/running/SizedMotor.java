package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

/**
 * How hard one of the range's engines pulls, and what it takes to turn it.
 *
 * <p>Claude's estimates: that it takes seven newton metres to turn over for each litre it sweeps, and a fifth of one
 * more for each hundred turns a minute, as is taken for those made to haul ({@link HaulingPulls}).
 *
 * @param figures the engine
 * @param pulling how hard it pulls, its throttle wide open
 * @param idle    how fast it idles, in turns a minute
 * @param limit   how fast its limiter lets it turn
 * @param heavy   how hard it is to speed up, in kilogram square metres
 */
record SizedMotor(EngineFigures figures, Pulling pulling, double idle, double limit, double heavy) {

    private static final double LITRE = 1_000;
    private static final double DRAGS = 7;
    private static final double RISING = 0.002;

    /** It. */
    Motor motor() {
        final double litres = figures.displacement() / LITRE;
        return new Motor(figures.name(), pulling, idle, limit, DRAGS * litres, RISING * litres, heavy);
    }
}
