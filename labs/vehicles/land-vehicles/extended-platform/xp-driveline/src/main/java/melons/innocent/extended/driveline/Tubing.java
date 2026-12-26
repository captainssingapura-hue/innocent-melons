package melons.innocent.extended.driveline;

/**
 * A propeller shaft's steel tube. In centimetres.
 *
 * @param round how far out it reaches
 * @param wall  how thick it is
 */
public record Tubing(double round, double wall) {

    /** Steel's stiffness and its weight, in newtons to the square metre and kilograms to the cubic. */
    private static final double STEEL = 2.06e11;
    private static final double DENSE = 7850;

    /** How many turns a minute it would whirl at, held at joints {@code length} apart: it must never turn as fast. */
    double whirls(final double length) {
        final double out = round / 100;
        final double in = out - wall / 100;
        final double gyration = Math.sqrt(out * out + in * in) / 2;
        final double long1 = length / 100;
        return 60 * Math.PI / 2 * Math.sqrt(STEEL / DENSE) * gyration / (long1 * long1);
    }
}
