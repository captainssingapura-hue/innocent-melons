package melons.innocent.core.driving;

import java.util.ArrayList;
import java.util.List;

/**
 * A road drawn for a trial: a straight, a bend of a radius turning so far to the right, and a straight, so wide, its
 * line a share of the way to the right of its middle, falling across by so much in the bend and climbing evenly.
 *
 * @param straight how long each straight is, in metres
 * @param radius   the bend's radius
 * @param turns    how far it turns, in radians, to the right as it is more
 * @param wide     how wide it is paved
 * @param tilt     how much it falls for a metre to the right, in the bend
 * @param climb    how much it rises for a metre along
 */
public record Drawn(double straight, double radius, double turns, double wide, double tilt, double climb) {

    private static final double STEP = 0.5;

    /** A flat road, a straight of 200 m, a half turn of {@code radius} to the right, and 200 m more, 7 m wide. */
    public Drawn(final double radius) {
        this(200, radius, Math.PI, 7, 0, 0);
    }

    /** It, as a road states itself. */
    public Sampled course() {
        final List<Across> told = new ArrayList<>();
        double x = 0;
        double z = 0;
        double heading = 0;
        double gone = 0;
        final double bend = radius * Math.abs(turns);
        final double whole = 2 * straight + bend;
        for (double s = 0; s <= whole + 1e-9; s += STEP) {
            final boolean in = s > straight && s < straight + bend;
            told.add(across(x, z, gone * climb, heading, in ? tilt : 0));
            final double turning = in ? Math.signum(turns) / radius : 0;
            final double middle = heading + turning * STEP / 2;
            x += STEP * Math.sin(middle);
            z += STEP * Math.cos(middle);
            heading += turning * STEP;
            gone += STEP;
        }
        return new Sampled(told);
    }

    private Across across(final double x, final double z, final double up, final double heading, final double falls) {
        final double half = wide / 2;
        final double rx = Math.cos(heading);
        final double rz = -Math.sin(heading);
        return new Across(x - half * rx, z - half * rz, up + half * falls, x + half * rx, z + half * rz, up - half
                * falls, x, z);
    }
}
