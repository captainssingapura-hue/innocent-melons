package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A shackle's form: two plates with a bush between them where it hangs from the frame, a spring's eye between them
 * below, and a bolt through each.
 *
 * @param pivot  where it hangs
 * @param eye    the middle of the spring's eye
 * @param half   half of how wide the spring is
 * @param held   its figures
 * @param shapes what it is shaped with
 */
record Shackled(Vec3 pivot, Vec3 eye, double half, Held held, Shapes shapes) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final double GAP = 0.05;
    private static final double PAST = 0.7;

    /** It. */
    Mesh mesh() {
        final double cheek = half + GAP + held.cheek() / 2;
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Vec3 off = ACROSS.times(side * cheek);
            made.add(plate(pivot.plus(off), eye.plus(off)));
        }
        made.add(shapes.drum(pivot.minus(ACROSS.times(half + GAP)), pivot.plus(ACROSS.times(half + GAP)),
                held.bush()));
        made.add(through(pivot, cheek + held.cheek() / 2 + PAST));
        made.add(through(eye, cheek + held.cheek() / 2 + PAST));
        return shapes.joined(made);
    }

    /** One of its plates, from {@code from} to {@code to}, its ends rounded about them. */
    private Mesh plate(final Vec3 from, final Vec3 to) {
        final Vec3 way = to.minus(from);
        final double wide = 2 * held.end();
        return new Plate(new Outlines(24).slot(new Spot(way.length() / 2, 0), way.length() + wide, wide), List.of(),
                from, way, way.cross(ACROSS).unit(), held.cheek()).mesh();
    }

    private Mesh through(final Vec3 at, final double reach) {
        return shapes.drum(at.minus(ACROSS.times(reach)), at.plus(ACROSS.times(reach)), held.bolt());
    }
}
