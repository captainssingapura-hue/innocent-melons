package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a fifth wheel rocks on, nose up and nose down, on each side, said as the right one: a bracket of three upright
 * ribs on a foot, and a pin through them and the lugs either side.
 *
 * @param at    the middle of the fifth wheel's top, where the trailer's pin is
 * @param size  how big the fifth wheel is
 * @param floor how high what the brackets stand on is
 */
record Rocker(Vec3 at, FifthWheelSize size, double floor) {

    private static final int ROUND = 40;
    private static final double ROOM = 0.05;
    /** The ribs: how thick, how wide at their feet, how far round the pin; and how far they are off the lugs. */
    private static final double RIB = 2;
    private static final double WIDE = 17;
    private static final double TIP = 3.6;
    private static final double OFF = 0.7;
    /** The foot: how thick, how long, how far off the bolts are; and the heads of those. */
    private static final double FOOT = 1.2;
    private static final double LONG = 25;
    private static final double BOLTS = 10.6;
    private static final double HEAD = 1.2;
    private static final double HIGH = 0.9;

    /** Where its pin's middle is. */
    Vec3 turns() {
        return at.plus(new Vec3((size.inner() + size.outer()) / 2, -size.pivot(), 0));
    }

    /** Where its foot stands. */
    Vec3 stands() {
        return new Vec3(turns().x(), floor, at.z());
    }

    /** The bracket: its foot, its ribs and its bolts' heads. */
    List<Mesh> bracket() {
        final Shapes shapes = new Shapes(ROUND);
        final double near = size.inner() + size.rib() / 2 + OFF;
        final double far = size.outer() - size.rib() / 2 - OFF;
        final double reach = turns().y() - floor - FOOT;
        final Outlines outlines = new Outlines(ROUND);
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(stands().plus(new Vec3(0, FOOT / 2 + ROOM / 2, 0)),
                far - near, FOOT - ROOM, LONG)));
        for (final double out : List.of(near + RIB / 2, (near + far) / 2, far - RIB / 2)) {
            all.add(new Plate(outlines.tab(WIDE, reach, TIP), List.of(outlines.circle(new Spot(0, reach),
                    size.round() + ROOM)), new Vec3(at.x() + out, floor + FOOT, at.z()), FifthWheel.AHEAD,
                    FifthWheel.UP, RIB).mesh());
        }
        for (final int end : List.of(1, -1)) {
            for (final double out : List.of(near + 2.4, far - 2.4)) {
                final Vec3 on = new Vec3(at.x() + out, floor + FOOT, at.z() + end * BOLTS);
                all.add(new Shapes(6).drum(on, on.plus(FifthWheel.UP.times(HIGH)), HEAD));
            }
        }
        return all;
    }

    /** The pin, from inside the inner lug out through the ear. */
    Mesh pin() {
        final Vec3 middle = new Vec3(at.x(), turns().y(), at.z());
        return new Shapes(ROUND).drum(middle.plus(FifthWheel.RIGHT.times(size.inner() - size.rib())),
                middle.plus(FifthWheel.RIGHT.times(size.over() / 2 - ROOM)), size.round());
    }
}
