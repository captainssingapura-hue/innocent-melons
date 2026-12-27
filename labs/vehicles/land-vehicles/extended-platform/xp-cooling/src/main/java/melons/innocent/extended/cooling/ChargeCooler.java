package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What cools the air an engine is pressed full of before it breathes it: ahead of the radiator, a core of flat tubes
 * from side to side, and a cast tank at each end, wide enough where its neck is for the pipe to go back past the
 * radiator. It comes in hot on the right and leaves on the left.
 *
 * @param middle the middle of its core
 * @param size   how big it is
 */
public record ChargeCooler(Vec3 middle, ChargeSize size) {

    public static final String CORE = "charge air cooler core";
    public static final String TANKS = "charge air cooler tanks";
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.03;
    private static final int ROUND = 32;

    /** Its neck on the right ({@code side} 1) or on the left (-1), pointing back out of it. */
    public Flange neck(final int side) {
        return new Flange(middle.plus(new Vec3(side * size.neck().out(), size.neck().up(), -size.front() / 2
                - size.neck().reach())), AHEAD.times(-1));
    }

    public Part core() {
        return CAST.part(CORE, Group.COOLING, false, Collections.singletonMap("middle", middle),
                new Shapes(12).joined(new TubeCore(middle, ACROSS, UP, size.half(), size.high(), size.deep(),
                        size.tubes(), size.tube()).meshes())).as(new ServiceParts.ChargeCoolerCore());
    }

    /** Both of them. Their points: "support", on the right; "in" and "out", its necks; and the core's "middle". */
    public Part tanks() {
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.addAll(tank(side));
            final Flange neck = neck(side);
            made.add(new BentPipe(new Course(List.of(neck.at().plus(AHEAD.times(size.neck().reach() + size.wall() / 2)),
                    neck.at()), 1), size.neck().round(), size.wall(), ROUND).mesh());
            for (final int over : List.of(-1, 0, 1)) {
                final Vec3 back = lug(side, over);
                made.add(shapes.drum(back.plus(AHEAD.times(GAP)), back.plus(AHEAD.times(size.stood())),
                        size.lugs().round()));
            }
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("support", lug(1, 0));
        named.put("in", neck(1).at());
        named.put("out", neck(-1).at());
        named.put("middle", middle);
        return CAST.part(TANKS, Group.COOLING, false, named, shapes.joined(made))
                .as(new ServiceParts.ChargeCoolerTanks());
    }

    /** The back of a lug. */
    private Vec3 lug(final int side, final int over) {
        return middle.plus(new Vec3(side * size.lugs().out(), over * size.lugs().up(), -size.front() / 2
                - size.stood()));
    }

    /** The one on {@code side}: narrow at its top and its bottom, its wall and what closes it at either end. */
    private List<Mesh> tank(final int side) {
        final double top = size.high() / 2 - size.wall();
        final double from = size.neck().up() - size.neck().round() - 2;
        final double to = size.neck().up() + size.neck().round() + 2;
        final double level = size.lugs().up() - size.lugs().round() - 2;
        final List<Mesh> made = new ArrayList<>(List.of(new Duct(List.of(at(side, -top, size.wide()),
                at(side, -level, size.wide()), at(side, from, size.mouth()), at(side, to, size.mouth()),
                at(side, Math.max(level, to + 4), size.wide()), at(side, top, size.wide())), ROUND).mesh()));
        for (final int end : List.of(1, -1)) {
            final Duct.Station last = at(side, end * (top + size.wall() / 2), size.wide());
            made.add(new Plate(last.inside().outline(ROUND, size.wall()), List.of(), last.middle(), AHEAD, ACROSS,
                    size.wall()).mesh());
        }
        return made;
    }

    /** What it is {@code up} from its middle, {@code wide} there. */
    private Duct.Station at(final int side, final double up, final double wide) {
        final double in = size.half() + TubeCore.SHEET + GAP;
        return new Duct.Station(middle.plus(new Vec3(side * (in + wide / 2), up, 0)), AHEAD, ACROSS,
                new Section(size.front() - 2 * size.wall(), wide - 2 * size.wall(), 6), size.wall());
    }

    /** How it is joined to {@code support} at {@code at}: its tanks first. */
    public List<Connection> joined(final Part support, final String at) {
        final Part tanks = tanks();
        return List.of(new Connection(TANKS, support, at, tanks, "support", Joining.BOLTED),
                new Connection(CORE, tanks, "middle", core(), "middle", Joining.SEATED));
    }
}
