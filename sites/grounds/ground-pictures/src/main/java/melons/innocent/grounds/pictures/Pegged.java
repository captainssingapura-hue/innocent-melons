package melons.innocent.grounds.pictures;

import java.util.List;

/**
 * Where a picture lies on the ground by spots of it whose places are known: three at least, not in a line. Whichever
 * way it is turned and however it is drawn out; three spots are fitted exactly, more as nearly as can be. That it
 * comes out north up and as large each way is then a sign the spots agree with one another.
 *
 * @param pegs the spots
 */
public record Pegged(List<Peg> pegs) {

    /** A spot of the picture, so far across and down, that is so far east and north, in metres. */
    public record Peg(double across, double down, double east, double north) {
    }

    public Pegged {
        pegs = List.copyOf(pegs);
        if (pegs.size() < 3) {
            throw new IllegalArgumentException("a picture is put on the ground by three spots at least");
        }
    }

    /** How far east the point so far across and down is. */
    public double east(final double across, final double down) {
        final double[] fit = fitted(true);
        return fit[0] + fit[1] * across + fit[2] * down;
    }

    /** How far north it is. */
    public double north(final double across, final double down) {
        final double[] fit = fitted(false);
        return fit[0] + fit[1] * across + fit[2] * down;
    }

    /** How many metres a point is across the picture, and down it. */
    public double metresAcross() {
        return Math.hypot(fitted(true)[1], fitted(false)[1]);
    }

    public double metresDown() {
        return Math.hypot(fitted(true)[2], fitted(false)[2]);
    }

    /** How far the picture is turned from north up, in degrees, clockwise above nothing. */
    public double turned() {
        return Math.toDegrees(Math.atan2(-fitted(false)[1], fitted(true)[1]));
    }

    /** How far off its own place the worst of the spots is put, in metres: nothing, for three. */
    public double astray() {
        double worst = 0;
        for (final Peg peg : pegs) {
            worst = Math.max(worst, Math.hypot(east(peg.across(), peg.down()) - peg.east(), north(peg.across(),
                    peg.down()) - peg.north()));
        }
        return worst;
    }

    /** The three numbers that give east, or north, from across and down: least squares over the spots. */
    private double[] fitted(final boolean east) {
        final double[][] sums = new double[3][3];
        final double[] wanted = new double[3];
        for (final Peg peg : pegs) {
            final double[] row = {1, peg.across(), peg.down()};
            for (int one = 0; one < 3; one++) {
                for (int other = 0; other < 3; other++) {
                    sums[one][other] += row[one] * row[other];
                }
                wanted[one] += row[one] * (east ? peg.east() : peg.north());
            }
        }
        final double whole = det(sums);
        if (Math.abs(whole) < 1e-9) {
            throw new IllegalArgumentException("the spots are in a line: they put the picture nowhere");
        }
        final double[] fit = new double[3];
        for (int column = 0; column < 3; column++) {
            final double[][] swapped = new double[3][];
            for (int row = 0; row < 3; row++) {
                swapped[row] = sums[row].clone();
                swapped[row][column] = wanted[row];
            }
            fit[column] = det(swapped) / whole;
        }
        return fit;
    }

    private double det(final double[][] of) {
        return of[0][0] * (of[1][1] * of[2][2] - of[1][2] * of[2][1]) - of[0][1] * (of[1][0] * of[2][2] - of[1][2]
                * of[2][0]) + of[0][2] * (of[1][0] * of[2][1] - of[1][1] * of[2][0]);
    }
}
