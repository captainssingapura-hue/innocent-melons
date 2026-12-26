package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/** Straight-sided forms, said by where their sides are: across, up and along. */
record Blocks() {

    /** What lies between these. */
    Mesh box(final double left, final double right, final double low, final double high, final double back,
             final double front) {
        return new Shapes(4).box(new Vec3((left + right) / 2, (low + high) / 2, (back + front) / 2), right - left,
                high - low, front - back);
    }

    /** What is {@code drawn} across and up, round to the left, with {@code holes} in it, from back to front. */
    Mesh upright(final List<Spot> drawn, final List<List<Spot>> holes, final double back, final double front) {
        return new Plate(drawn, holes, new Vec3(0, 0, (back + front) / 2), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                front - back).mesh();
    }

    /** Several as one part. */
    Mesh joined(final List<Mesh> forms) {
        return new Shapes(4).joined(forms);
    }
}
