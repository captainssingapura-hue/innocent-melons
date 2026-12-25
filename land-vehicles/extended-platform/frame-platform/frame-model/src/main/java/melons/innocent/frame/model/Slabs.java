package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Plates and bars where they are in a frame, each a drawing carried on square to itself from one place to another:
 * across the frame, up it or along it. In centimetres.
 */
record Slabs() {

    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** One drawn from the side, each spot so far along the frame and so high, from {@code from} out to {@code to}. */
    Mesh across(final List<Spot> drawn, final double from, final double to) {
        return across(drawn, List.of(), from, to);
    }

    /** The same, {@code holes} in it. */
    Mesh across(final List<Spot> drawn, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(drawn, holes, RIGHT.times((from + to) / 2), AHEAD, UP, to - from).mesh();
    }

    /** One drawn from above, each spot so far out and so far along, {@code holes} in it, from {@code from} up. */
    Mesh up(final List<Spot> drawn, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(drawn, holes, UP.times((from + to) / 2), RIGHT, AHEAD, to - from).mesh();
    }

    /** One drawn from an end, each spot so far out and so high, {@code holes} in it, from {@code from} ahead. */
    Mesh along(final List<Spot> drawn, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(drawn, holes, AHEAD.times((from + to) / 2), RIGHT, UP, to - from).mesh();
    }

    /** A box between two corners of it, the first the least every way. */
    Mesh box(final Vec3 least, final Vec3 most) {
        return along(oblong(least.x(), most.x(), least.y(), most.y()), List.of(), least.z(), most.z());
    }

    /** An oblong's drawing. */
    List<Spot> oblong(final double left, final double right, final double low, final double high) {
        return List.of(new Spot(left, low), new Spot(right, low), new Spot(right, high), new Spot(left, high));
    }

    /**
     * A channel's drawing, its web upright: that one's outer side at {@code web}, its flanges' edges at {@code edge},
     * its sheet {@code thick}.
     */
    List<Spot> channel(final double web, final double edge, final double low, final double high, final double thick) {
        final double within = web + Math.copySign(thick, edge - web);
        return List.of(new Spot(web, low), new Spot(edge, low), new Spot(edge, low + thick),
                new Spot(within, low + thick), new Spot(within, high - thick), new Spot(edge, high - thick),
                new Spot(edge, high), new Spot(web, high));
    }
}
