package melons.innocent.powertrain.petrol;

/**
 * When a pushrod engine's valves open and how far, counted as {@link ValveTiming} counts, in degrees of crank from the
 * cylinder's firing. Each is lifted as far as its figures say, smoothly up and down again. How long each is open is
 * worked out from what is published for the engine, 201 degrees for an inlet and 212 for an exhaust with their lifters
 * 0.05 in up or more; that the two are open the most 111 degrees of the camshaft apart is an estimate, the published
 * figure of the same engine as tuned for racing, as is that they share that evenly about the piston's top.
 *
 * @param pushrod the engine's figures
 */
record PushrodTiming(PushrodFigures pushrod) {
    private static final double INLET_OPEN = 201;
    private static final double EXHAUST_OPEN = 212;
    /** How far up a lifter is when they are counted open. */
    private static final double COUNTED = 0.127;
    private static final double APART = 111;

    /** How far through the cycle from firing an inlet's or an exhaust's valve is lifted the most. */
    double peak(final boolean inlet) {
        return Firing.CYCLE / 2 + (inlet ? APART : -APART);
    }

    /** How long a valve is off its seat, in degrees of crank. */
    double open(final boolean inlet) {
        final double lobe = pushrod.most(inlet) / pushrod.valves().rocker();
        final double counted = inlet ? INLET_OPEN : EXHAUST_OPEN;
        return counted * Math.PI / Math.acos(2 * COUNTED / lobe - 1);
    }

    /** How far a valve is lifted {@code since} degrees of crank after its cylinder fired. */
    double lift(final boolean inlet, final double since) {
        final double from = since - peak(inlet);
        final double d = ((from % Firing.CYCLE) + Firing.CYCLE * 1.5) % Firing.CYCLE - Firing.CYCLE / 2;
        final double half = open(inlet) / 2;
        return Math.abs(d) >= half ? 0 : pushrod.most(inlet) * (1 + Math.cos(Math.PI * d / half)) / 2;
    }
}
