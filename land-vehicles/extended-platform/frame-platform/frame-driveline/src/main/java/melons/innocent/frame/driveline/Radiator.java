package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The radiator: a core of flat tubes from side to side, and a plastic tank at each end of it, with a neck on the back,
 * the water coming in high on one side and leaving low on the other, and a pin up and one down that it is held by. The
 * fins between the tubes are not drawn.
 *
 * @param bottom how high over the ground the bottom of its tanks is
 * @param along  where its middle is, ahead of the front axle
 * @param size   how big it is
 */
record Radiator(double bottom, double along, RadiatorSize size) {

    static final String CORE = "radiator core";
    static final String TANKS = "radiator tanks";
    /** Its core's tubes, the sheet they are made of, and the plates round it. */
    private static final double TUBE = 0.35;
    private static final double THIN = 0.04;
    private static final double SHEET = 0.2;
    /** The tanks' walls; the pins. */
    private static final double WALL = 0.25;
    static final double PIN = 0.6;
    static final double PIN_LONG = 1.5;
    /** How far the necks reach behind the tanks. */
    private static final double REACH = 5;
    private static final double GAP = 0.03;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** The middle of its core. */
    Vec3 middle() {
        return new Vec3(0, bottom + size.tankHigh() / 2, along);
    }

    /** Where the water comes in and where it leaves, each pointing back out of its neck. */
    Flange inlet() {
        return neck(size.side() * tank(), bottom + size.tankHigh() - size.end());
    }

    Flange outlet() {
        return neck(-size.side() * tank(), bottom + size.end());
    }

    private Flange neck(final double out, final double up) {
        return new Flange(new Vec3(out, up, along - size.tankDeep() / 2 - REACH), AHEAD.times(-1));
    }

    /** Where a pin meets its tank, on the right: the one under it, or the one on top. */
    Vec3 pin(final boolean top) {
        return new Vec3(tank(), bottom + (top ? size.tankHigh() : 0), along);
    }

    /** How far out the tanks' middles are. */
    double tank() {
        return size.half() + SHEET + GAP + size.tank() / 2;
    }

    Part core() {
        final Shapes shapes = new Shapes(12);
        final double pitch = size.high() / size.tubes();
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < size.tubes(); k++) {
            final Vec3 at = middle().plus(UP.times((k + 0.5) * pitch - size.high() / 2));
            for (final int side : List.of(1, -1)) {
                made.add(shapes.box(at.plus(UP.times(side * (TUBE - THIN) / 2)), 2 * size.half(), THIN, size.deep()));
                made.add(shapes.box(at.plus(AHEAD.times(side * (size.deep() - THIN) / 2)), 2 * size.half(),
                        TUBE - 2 * THIN, THIN));
            }
        }
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(middle().plus(ACROSS.times(side * (size.half() + SHEET / 2))), SHEET, size.high(),
                    size.deep() + 0.8));
            made.add(shapes.box(middle().plus(UP.times(side * (size.high() / 2 + SHEET / 2))), 2 * size.half(), SHEET,
                    size.deep()));
        }
        return new Making(new Made(Material.ALUMINIUM, true)).part(CORE, Group.COOLING, false,
                Map.of("middle", middle()), shapes.joined(made)).as(new ServiceParts.RadiatorCore());
    }

    Part tanks() {
        final Shapes shapes = new Shapes(24);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Vec3 at = middle().plus(ACROSS.times(side * tank()));
            final double wall = size.tankHigh() - 2 * WALL;
            made.add(new Plate(cut(0), List.of(cut(WALL)), at, ACROSS, AHEAD, wall).mesh());
            for (final int end : List.of(1, -1)) {
                final Vec3 cap = at.plus(UP.times(end * (size.tankHigh() - WALL) / 2));
                made.add(new Plate(cut(0), List.of(), cap, ACROSS, AHEAD, WALL).mesh());
                final Vec3 pin = at.plus(UP.times(end * size.tankHigh() / 2));
                made.add(shapes.drum(pin, pin.plus(UP.times(end * PIN_LONG)), PIN));
            }
            final Flange neck = side == size.side() ? inlet() : outlet();
            made.add(new BentPipe(new Course(List.of(neck.at().minus(neck.way().times(REACH)), neck.at()), 1),
                    size.neck(), 0.3, 24).mesh());
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", middle());
        named.put("in", inlet().at());
        named.put("out", outlet().at());
        for (final int side : List.of(1, -1)) {
            final String which = side > 0 ? ", right" : ", left";
            named.put("lower pin" + which, new Vec3(side * tank(), pin(false).y(), along));
            named.put("upper pin" + which, new Vec3(side * tank(), pin(true).y(), along));
        }
        return new Making(new Made(Material.PLASTIC, true)).part(TANKS, Group.COOLING, false, named,
                shapes.joined(made)).as(new ServiceParts.RadiatorTanks());
    }

    /** A tank cut across, {@code in} from its outside, its corners taken off. */
    private List<Spot> cut(final double in) {
        final double u = size.tank() / 2 - in;
        final double v = size.tankDeep() / 2 - in;
        final double off = 1 - in * 0.4;
        return List.of(new Spot(-u + off, -v), new Spot(u - off, -v), new Spot(u, -v + off), new Spot(u, v - off),
                new Spot(u - off, v), new Spot(-u + off, v), new Spot(-u, v - off), new Spot(-u, -v + off));
    }
}
