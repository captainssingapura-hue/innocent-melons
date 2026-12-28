package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;

/** The heads of the bolts a truck's frame is held together by; their shanks, inside what they hold, are not drawn. */
record BoltHead() {

    /** From its middle to its corners, and how deep it is, in centimetres. */
    static final double ROUND = 1.2;
    static final double DEEP = 0.9;
    private static final int SIDES = 6;

    /** One on a face at {@code at}, standing out of it {@code way}, which is one long. */
    Mesh on(final Vec3 at, final Vec3 way) {
        return new Shapes(SIDES).drum(at, at.plus(way.times(DEEP)), ROUND);
    }
}
