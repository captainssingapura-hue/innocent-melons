package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/** Something round on a crank's axis past its last bearings: a length of it, a flange, or what is made on it. */
public interface OnCrank {

    /** It, {@code round} flat sides round. */
    Mesh mesh(int round);

    /**
     * A round length, on the crank's axis or, a pin, out from it.
     *
     * @param middle where its middle is, seen along the crank
     * @param from   where along the crank it begins
     * @param to     where it ends
     * @param radius how far round it is
     */
    record Journal(Spot middle, double from, double to, double radius) implements OnCrank {
        @Override
        public Mesh mesh(final int round) {
            return new Shapes(round).drum(new Vec3(middle.u(), middle.v(), from), new Vec3(middle.u(), middle.v(), to),
                    radius);
        }
    }

    /**
     * A flange something is bolted to, or the end of a nose: its bolts' holes in a ring round it.
     *
     * @param from   where along the crank it begins
     * @param to     where it ends
     * @param radius how far round it is
     * @param bolts  how many bolts
     * @param out    how far from its middle they are
     * @param hole   how far round a hole is
     */
    record Bolted(double from, double to, double radius, int bolts, double out, double hole) implements OnCrank {

        private static final int HOLE_ROUND = 12;

        @Override
        public Mesh mesh(final int round) {
            final List<List<Spot>> holes = new ArrayList<>();
            for (int i = 0; i < bolts; i++) {
                final double t = 2 * Math.PI * i / bolts;
                holes.add(new Outlines(HOLE_ROUND).circle(new Spot(out * Math.cos(t), out * Math.sin(t)), hole));
            }
            return new Plate(new Outlines(round).circle(new Spot(0, 0), radius), holes,
                    new Vec3(0, 0, (from + to) / 2), new Vec3(1, 0, 0), new Vec3(0, 1, 0), to - from).mesh();
        }
    }
}
