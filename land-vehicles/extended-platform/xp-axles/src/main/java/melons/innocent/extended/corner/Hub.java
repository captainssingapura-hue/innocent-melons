package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A hub's figures: how round its flange is, and the studs its wheel is bolted on by, if they are drawn.
 *
 * @param round  how round it is
 * @param studs  how many studs it has; none, and none are drawn
 * @param circle how far across the circle they stand on is
 * @param length how far they stand out of its face
 */
public record Hub(double round, int studs, double circle, double length) {

    private static final double STUD = 0.7;

    /** The GLM's, its studs not drawn. */
    public Hub() {
        this(7.5, 0, 0, 0);
    }

    /** It, from {@code from} in the carrier out to its face at {@code face}. */
    public Mesh mesh(final Vec3 from, final Vec3 face, final Shapes shapes) {
        final Mesh flange = shapes.drum(from, face, round);
        if (studs == 0) {
            return flange;
        }
        final List<Mesh> all = new ArrayList<>(List.of(flange));
        final Vec3 out = face.minus(from).unit();
        for (int k = 0; k < studs; k++) {
            final double turn = 2 * Math.PI * k / studs;
            final Vec3 at = face.plus(new Vec3(0, Math.cos(turn), Math.sin(turn)).times(circle / 2));
            all.add(shapes.drum(at.minus(out), at.plus(out.times(length)), STUD));
        }
        return shapes.joined(all);
    }
}
