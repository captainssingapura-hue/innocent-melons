package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A ring with its teeth inside, for a gear to roll round in it: what is between two of them is as the tooth of a gear
 * with as many teeth outside, pressed on at 20 degrees. They run straight along it.
 *
 * @param teeth  how many teeth
 * @param module how far across its pitch round is for each
 * @param slack  how much wider than half of what it has what is between two teeth is
 * @param out    how far round it is outside
 */
public record ToothedRing(int teeth, double module, double slack, double out) {

    private static final double PRESSED = Math.toRadians(20);
    /** How far a tooth stands in from the pitch round, and how far out from it its foot is, in modules. */
    private static final double OVER = 0.9;
    private static final double UNDER = 1.25;

    public ToothedRing {
        if (out <= teeth * module / 2 + UNDER * module) {
            throw new IllegalArgumentException(teeth + " teeth of " + module + " in a ring of " + out);
        }
    }

    /** How far from its middle a gear rolls on it. */
    public double pitch() {
        return teeth * module / 2;
    }

    /** How far from its middle its teeth begin. */
    public double tip() {
        return pitch() - OVER * module;
    }

    /**
     * Its form, about the gearbox's own line, from {@code from} to {@code to} behind where that is bolted to its
     * engine, the middle of what is between two teeth {@code turned} round from across toward up.
     */
    public Mesh form(final double from, final double to, final double turned) {
        final List<Spot> inside = new ArrayList<>();
        final double foot = pitch() + UNDER * module;
        for (int k = 0; k < teeth; k++) {
            final double middle = turned + 2 * Math.PI * k / teeth;
            for (final double r : new double[] {tip(), pitch(), foot}) {
                inside.add(at(r, middle - half(r)));
            }
            for (final double r : new double[] {foot, pitch(), tip()}) {
                inside.add(at(r, middle + half(r)));
            }
        }
        return new Plate(new Outlines(96).circle(new Spot(0, 0), out), List.of(inside),
                new Vec3(0, 0, -(from + to) / 2), new Vec3(1, 0, 0), new Vec3(0, 1, 0), to - from).mesh();
    }

    /** How far round half of what is between two teeth is, {@code r} from the middle. */
    private double half(final double r) {
        final double base = Math.min(1, pitch() * Math.cos(PRESSED) / r);
        return Math.PI / (2 * teeth) + slack / (2 * pitch()) + rolled(PRESSED) - rolled(Math.acos(base));
    }

    private double rolled(final double angle) {
        return Math.tan(angle) - angle;
    }

    private Spot at(final double r, final double turn) {
        return new Spot(r * Math.cos(turn), r * Math.sin(turn));
    }
}
