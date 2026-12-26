package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * The core of what gives heat to the air that goes through it: flat tubes side by side, and a plate on each of its four
 * edges. The fins between the tubes are not drawn.
 *
 * @param middle its middle
 * @param run    which way its tubes run
 * @param stack  which way one tube is from the next, square to that
 * @param half   how far either way from its middle the tubes reach
 * @param high   how far they are stacked
 * @param deep   how deep it is, ahead
 * @param tubes  how many tubes there are
 * @param tube   how thick a tube is
 */
record TubeCore(Vec3 middle, Vec3 run, Vec3 stack, double half, double high, double deep, int tubes, double tube) {

    /** The plates round it. */
    static final double SHEET = 0.2;
    /** What the tubes are made of. */
    private static final double THIN = 0.04;
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** It, as closed forms. */
    List<Mesh> meshes() {
        final double pitch = high / tubes;
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < tubes; k++) {
            final Vec3 at = middle.plus(stack.times((k + 0.5) * pitch - high / 2));
            for (final int side : List.of(1, -1)) {
                made.add(box(at.plus(stack.times(side * (tube - THIN) / 2)), 2 * half, THIN, deep));
                made.add(box(at.plus(AHEAD.times(side * (deep - THIN) / 2)), 2 * half, tube - 2 * THIN, THIN));
            }
        }
        for (final int side : List.of(1, -1)) {
            made.add(box(middle.plus(run.times(side * (half + SHEET / 2))), SHEET, high, deep + 0.8));
            made.add(box(middle.plus(stack.times(side * (high / 2 + SHEET / 2))), 2 * half, SHEET, deep));
        }
        return made;
    }

    /** A box so long the way the tubes run, so wide the way they are stacked, and so deep. */
    private Mesh box(final Vec3 at, final double along, final double over, final double ahead) {
        final Vec3 size = run.times(along).plus(stack.times(over));
        return new Shapes(12).box(at, Math.abs(size.x()), Math.abs(size.y()), ahead);
    }
}
