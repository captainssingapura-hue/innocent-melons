package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A radiator: a core of flat tubes, and a plastic tank at each end of them, with a neck on its back, and at each end of
 * a tank a pin that it is held by. A light vehicle's tubes run from side to side, the water coming in high on one side
 * and leaving low on the other; a truck's run down, the water coming in to one end of the tank on top and leaving by
 * the other end of the one under it.
 *
 * @param middle the middle of its core
 * @param down   whether the water runs down through it, and not across
 * @param size   how big it is, stood so that its tubes run across: turned on its side if they run down
 */
public record Radiator(Vec3 middle, boolean down, RadiatorSize size) {

    public static final String CORE = "radiator core";
    public static final String TANKS = "radiator tanks";
    /** How thick its core's tubes are. */
    private static final double TUBE = 0.35;
    /** The tanks' walls; the pins. */
    private static final double WALL = 0.25;
    static final double PIN = 0.6;
    private static final double PIN_LONG = 1.5;
    /** How far the necks reach behind the tanks. */
    private static final double REACH = 5;
    private static final double GAP = 0.03;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** Which way its tubes run, and which way one is from the next. */
    Vec3 run() {
        return down ? UP : ACROSS;
    }

    Vec3 stack() {
        return down ? ACROSS : UP;
    }

    /** How far out from its middle its core reaches, and how far up. */
    double out() {
        return down ? size.high() / 2 : size.half();
    }

    double up() {
        return down ? size.half() : size.high() / 2;
    }

    /** How high the bottom of its tanks is. */
    public double bottom() {
        return middle.y() - (down ? tank() + size.tank() / 2 : size.tankHigh() / 2);
    }

    /** Where the water comes in and where it leaves, each pointing back out of its neck. */
    public Flange inlet() {
        return neck(size.side(), 1);
    }

    public Flange outlet() {
        return neck(-size.side(), -1);
    }

    private Flange neck(final int which, final int end) {
        return new Flange(middle.plus(run().times(which * tank())).plus(stack().times(end * (size.tankHigh() / 2
                - size.end()))).minus(AHEAD.times(size.tankDeep() / 2 + REACH)), AHEAD.times(-1));
    }

    /** Where a pin meets its tank on the right: of the two there, the upper or the lower. */
    Vec3 pin(final boolean upper) {
        return down ? pin(upper ? 1 : -1, 1) : pin(1, upper ? 1 : -1);
    }

    /** Where the pin at one {@code end} of one tank meets it, {@code which} being 1 or -1 the way the tubes run. */
    Vec3 pin(final int which, final int end) {
        return middle.plus(run().times(which * tank())).plus(stack().times(end * size.tankHigh() / 2));
    }

    /** How far from its middle, the way the tubes run, the tanks' middles are. */
    double tank() {
        return size.half() + TubeCore.SHEET + GAP + size.tank() / 2;
    }

    public Part core() {
        return new Making(new Made(Material.ALUMINIUM, true)).part(CORE, Group.COOLING, false,
                Collections.singletonMap("middle", middle), new Shapes(12).joined(new TubeCore(middle, run(), stack(),
                        size.half(), size.high(), size.deep(), size.tubes(), TUBE).meshes()))
                .as(new ServiceParts.RadiatorCore());
    }

    public Part tanks() {
        final Shapes shapes = new Shapes(24);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Vec3 at = middle.plus(run().times(side * tank()));
            made.add(slab(at, List.of(cut(WALL)), size.tankHigh() - 2 * WALL));
            for (final int end : List.of(1, -1)) {
                made.add(slab(at.plus(stack().times(end * (size.tankHigh() - WALL) / 2)), List.of(), WALL));
                final Vec3 pin = pin(side, end);
                made.add(shapes.drum(pin, pin.plus(stack().times(end * PIN_LONG)), PIN));
            }
            final Flange neck = side == size.side() ? inlet() : outlet();
            made.add(new BentPipe(new Course(List.of(neck.at().minus(neck.way().times(REACH)), neck.at()), 1),
                    size.neck(), 0.3, 24).mesh());
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", middle);
        named.put("in", inlet().at());
        named.put("out", outlet().at());
        for (final int side : List.of(1, -1)) {
            final String which = side > 0 ? ", right" : ", left";
            for (final int over : List.of(-1, 1)) {
                named.put((over > 0 ? "upper pin" : "lower pin") + which, down ? pin(over, side) : pin(side, over));
            }
        }
        return new Making(new Made(Material.PLASTIC, true)).part(TANKS, Group.COOLING, false, named,
                shapes.joined(made)).as(new ServiceParts.RadiatorTanks());
    }

    /** As much of a tank as is {@code length} from end to end. */
    private Mesh slab(final Vec3 at, final List<List<Spot>> holes, final double length) {
        return new Plate(cut(0), holes, at, run(), AHEAD, length).mesh();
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
