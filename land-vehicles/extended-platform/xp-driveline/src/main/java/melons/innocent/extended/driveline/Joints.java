package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.vehiclelab.forms.Clevis;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

/**
 * What a propeller shaft's universal joints are made up of, each on its own.
 *
 * @param size   how big they are
 * @param shapes what they are shaped with
 */
record Joints(JointSize size, Shapes shapes) {

    private static final double PLATE = 1.2;
    private static final int ROUND = 24;

    /** The middle of the joint bolted to {@code flange}. */
    Vec3 at(final Flange flange) {
        return flange.at().plus(flange.way().times(size.reach()));
    }

    /** What is bolted to {@code flange}, before the joint. */
    Mesh plate(final Flange flange) {
        return shapes.drum(flange.at(), flange.at().plus(flange.way().times(PLATE)), size.plate());
    }

    /** A yoke about {@code joint}, out {@code way} from it, its ears on pins along {@code pin}. */
    Mesh yoke(final Vec3 joint, final Vec3 way, final Vec3 pin) {
        return yoke(joint, way, pin, size.yoke());
    }

    /** One that reaches {@code far}. */
    Mesh yoke(final Vec3 joint, final Vec3 way, final Vec3 pin, final double far) {
        return new Clevis(joint, joint.plus(way.times(far)), pin, size.apart(), size.ear(), size.tip(), size.pin(),
                size.wide(), ROUND).mesh();
    }

    /** One of the two pins, square to each other, that join its yokes. */
    Mesh spider(final Vec3 joint, final Vec3 pin) {
        final Vec3 reach = pin.times(size.apart() / 2 + size.ear());
        return shapes.drum(joint.minus(reach), joint.plus(reach), size.pin());
    }

    Mesh sleeve(final Vec3 a, final Vec3 b, final double outer, final double inner) {
        return new Sleeve(a.plus(b).times(0.5), b.minus(a), b.minus(a).length(), outer, inner, ROUND).mesh();
    }

    /** {@code v}, square to {@code about}, turned {@code by} radians about it. */
    Vec3 turned(final Vec3 v, final Vec3 about, final double by) {
        return v.times(Math.cos(by)).plus(about.cross(v).times(Math.sin(by)));
    }

    /** How far {@code a} is off {@code b}, in degrees. */
    double angle(final Vec3 a, final Vec3 b) {
        return Math.toDegrees(Math.acos(Math.min(1, a.dot(b) / a.length() / b.length())));
    }
}
