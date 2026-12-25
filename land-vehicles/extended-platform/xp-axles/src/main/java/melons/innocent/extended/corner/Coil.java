package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A coil spring, wound of round wire, its last turn at each end closed up on the one before it to sit flat. Each end
 * stays square to what it sits on, and it bends between them.
 *
 * @param from     the middle of its seat
 * @param leaving  the way square off its seat
 * @param to       the middle of its top
 * @param arriving the way square into its top
 * @param reach    how far from its middle line its wire's middle is
 * @param wire     how round its wire is
 * @param turns    how many times round it goes, its ends' turns too
 */
public record Coil(Vec3 from, Vec3 leaving, Vec3 to, Vec3 arriving, double reach, double wire, double turns) {

    private static final int STEPS = 24;

    public Coil {
        if (turns <= 2 || to.minus(from).length() <= 2 * wire * (turns + 1)) {
            throw new IllegalArgumentException("room between a spring's turns, not " + turns + " in "
                    + to.minus(from).length());
        }
    }

    /** A straight one. */
    public Coil(final Vec3 from, final Vec3 to, final double reach, final double wire, final double turns) {
        this(from, to.minus(from).unit(), to, to.minus(from).unit(), reach, wire, turns);
    }

    /** It. */
    public Mesh mesh(final Shapes shapes) {
        final List<Vec3> path = new ArrayList<>();
        final int steps = (int) Math.round(turns * STEPS);
        for (int k = 0; k <= steps; k++) {
            final double turn = turns * k / steps;
            final double angle = 2 * Math.PI * turn;
            final double share = risen(turn) / length();
            final Vec3 way = way(share);
            final Vec3 aside = way.cross(aside()).unit();
            final Vec3 ahead = aside.cross(way).unit();
            path.add(middle(share).plus(aside.times(reach * Math.cos(angle)))
                    .plus(ahead.times(reach * Math.sin(angle))));
        }
        return shapes.pipe(path, wire);
    }

    /** A way its line does not run: ahead, or to the right for one that itself runs ahead. */
    private Vec3 aside() {
        return Math.abs(leaving.unit().z()) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
    }

    private double length() {
        return to.minus(from).length();
    }

    /** Its middle line, {@code s} of the way from its seat to its top. */
    private Vec3 middle(final double s) {
        final double bent = s * (1 - s) * length();
        return from.plus(to.minus(from).times(s * s * (3 - 2 * s)))
                .plus(leaving.times(bent * (1 - s))).minus(arriving.times(bent * s));
    }

    /** The way that line runs there. */
    private Vec3 way(final double s) {
        return to.minus(from).times(6 * s * (1 - s)).plus(leaving.times(length() * (1 - s) * (1 - 3 * s)))
                .plus(arriving.times(length() * s * (3 * s - 2))).unit();
    }

    /** How far up it has got after {@code turn} turns. */
    private double risen(final double turn) {
        final double closed = 2 * wire;
        final double open = (length() - 2 * wire - 2 * closed) / (turns - 2);
        return wire + closed * (Math.min(turn, 1) + Math.max(0, turn - turns + 1))
                + open * Math.clamp(turn - 1, 0, turns - 2);
    }
}
