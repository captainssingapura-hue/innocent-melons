package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;

/**
 * What covers a piece of the Earth by how high it is over the sea and how steep, said as three lines, in metres:
 * snow lies from the snow line up wherever it can; under it bare scree down to where meadow begins; meadow down to
 * the tree line, and forest under that; and bare rock wherever it is too steep for whatever would be there. The lines
 * are rough figures for a place, not measured.
 */
public record Covering(double snow, double bare, double trees) {

    /** How much upward a slope must face for snow to lie on it, for scree or meadow, and for forest to stand. */
    private static final double SNOW_LIES = 0.62;
    private static final double GENTLE = 0.78;
    private static final double WOODED = 0.6;

    /** What covers a spot so high over the sea, in metres, that faces so much upward. */
    public Ground cover(final double sea, final double upward) {
        if (sea >= snow && upward >= SNOW_LIES) {
            return Ground.SNOW;
        }
        if (sea < trees) {
            return upward >= WOODED ? Ground.FOREST : Ground.ROCK;
        }
        if (upward < GENTLE) {
            return Ground.ROCK;
        }
        return sea >= bare ? Ground.SCREE : Ground.GRASS;
    }
}
