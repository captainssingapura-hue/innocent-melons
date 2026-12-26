package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.SeatStand;

/**
 * How high and how far along what a seat stands on is, as the seat is moved; and boxes there, said from its middle.
 *
 * @param inside the figures of the inside it is in
 */
record SeatLevels(CabInside inside) {

    /** How far along the hips are at rest, and as the frame has been carried. */
    double hips() {
        return inside.seat().hip().along();
    }

    double carried() {
        return inside.seat().carried().along();
    }

    /** How high the base's plate's top is, the pins in its cheeks, those in the frame, and that plate's underside. */
    double deck() {
        return inside.floor() + inside.thick(new InsideParts.SeatBase());
    }

    double low() {
        return inside.driver().heel().up() + is().arm().low();
    }

    double high() {
        return inside.seat().carried().up() - is().arm().high();
    }

    double under() {
        return inside.seat().carried().up() - is().frame();
    }

    /** How far behind its foot an arm's top is. */
    double reach() {
        return is().back(inside.seat().risen());
    }

    /** A plate from {@code low} up, as far each way of the hips, at {@code along}, as both are. */
    Mesh plate(final double low, final double thick, final double along) {
        final SeatStand.Sides plate = is().plate();
        return box(-plate.half(), 2 * plate.half(), low, low + thick, along + plate.back(), along + plate.front());
    }

    Mesh box(final double from, final double wide, final double low, final double high, final double back,
             final double front) {
        return new Blocks().box(middle() + from, middle() + from + wide, low, high, back, front);
    }

    /** How far out the seat's middle is. */
    double middle() {
        return inside.seat().hip().across();
    }

    SeatStand is() {
        return inside.seat().stand();
    }

    /** The place so far {@code off} the seat's middle. */
    Vec3 at(final double off, final double up, final double along) {
        return new Vec3(middle() + off, up, along);
    }
}
