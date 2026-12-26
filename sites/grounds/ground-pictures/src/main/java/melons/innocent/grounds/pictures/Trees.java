package melons.innocent.grounds.pictures;

/**
 * Trees told from open ground in what is seen from above. The ground is looked at every half metre, however large a
 * picture's points are: a spot is of trees if it is dark, as evergreens are whatever the season, or if the brightness
 * of the ground within a metre of it is spread wide, as bare boughs over snow are. Measured over ground and not over
 * points, a picture enlarged past what it holds is not taken for smooth all over.
 *
 * @param seen the ground as it is seen
 */
public record Trees(Seen seen) {

    /** How far the brightness about a spot is spread before it is rough, and how dark a spot of trees is, of 255. */
    private static final double ROUGH = 14;
    private static final double DARK = 95;
    /** How far apart the spots of ground looked at are, in metres. */
    static final double SPOT = 0.5;

    /**
     * How much of a square of ground is trees, of one: the square whose south-west corner is so far east and north
     * and whose side is so long. Nothing where none of it is shown.
     */
    public double share(final double west, final double south, final double side) {
        int trees = 0;
        int all = 0;
        for (double y = south + SPOT / 2; y < south + side; y += SPOT) {
            for (double x = west + SPOT / 2; x < west + side; x += SPOT) {
                final double here = seen.bright(x, y);
                if (here >= 0) {
                    trees += here < DARK || spread(x, y) > ROUGH ? 1 : 0;
                    all++;
                }
            }
        }
        return all == 0 ? 0 : (double) trees / all;
    }

    /** How far the brightness of the ground within a metre of a spot is spread. */
    private double spread(final double east, final double north) {
        double sum = 0;
        double squares = 0;
        int all = 0;
        for (int along = -2; along <= 2; along++) {
            for (int beside = -2; beside <= 2; beside++) {
                final double bright = seen.bright(east + beside * SPOT, north + along * SPOT);
                if (bright >= 0) {
                    sum += bright;
                    squares += bright * bright;
                    all++;
                }
            }
        }
        return all == 0 ? 0 : Math.sqrt(Math.max(0, squares / all - sum / all * (sum / all)));
    }
}
