package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An automatic gearbox, lengthwise behind its engine: one casting, its bell round the torque converter, its case
 * narrowing behind, its pan of oil under it, and the pad it rests on near its back; its output shaft standing out of
 * it. As long as a pickup's ten-speed is listed, 36 inches with its shaft; how round it is and its pan are chosen. The
 * gears, the clutches and the pump in it are not drawn.
 *
 * @param engine where it is bolted to the engine, on the crank's line
 * @param rest   the middle of what it rests on; said, as all of it is, with the crank level
 * @param shapes what it is shaped with
 */
public record Gearbox(Vec3 engine, Vec3 rest, Shapes shapes) {

    /** From the engine to the back of its case, and to the end of its shaft. */
    public static final double CASE = 86;
    public static final double LENGTH = 91.4;
    /** What it is bolted to the transfer case by, how round. */
    static final double BACK = 10.5;
    private static final Vec3 BEHIND = new Vec3(0, 0, -1);
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final double WALL = 0.6;
    private static final double SHAFT = 2.2;
    /** Its bell, how round at the engine; the converter in it. */
    private static final double BELL = 18.5;
    private static final double CONVERTER = 13;
    /** Its pan: from where to where, how wide, how far under the crank's line its rim is and its floor. */
    private static final double PAN_FROM = 24;
    private static final double PAN_TO = 69;
    private static final double PAN_WIDE = 27;
    private static final double RIM = 9.5;
    private static final double FLOOR = 18;
    private static final double SHEET = 0.3;

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("engine", engine);
        named.put("converter", at(1.5));
        named.put("rest", rest);
        named.put("transfer case", at(CASE));
        return CAST.part("gearbox", Group.DRIVELINE, false, named, form()).as(new DriveParts.AutomaticGearbox());
    }

    /** The torque converter in its bell, turned by the engine's flywheel. */
    public Part converter() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front", at(1.5));
        return STEEL.part("torque converter", Group.DRIVELINE, false, named, shapes.joined(List.of(
                shapes.drum(at(1.5), at(4.5), CONVERTER - 1), shapes.drum(at(4.4), at(10), CONVERTER),
                shapes.drum(at(9.9), at(12), CONVERTER - 2.5), shapes.drum(at(11.9), at(18), 2.6))))
                .as(new DriveParts.TorqueConverter());
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>();
        made.add(new Casing(List.of(new Spot(0, BELL), new Spot(5, BELL - 0.6), new Spot(13, 15.6),
                new Spot(20, 13.2), new Spot(48, 12.4), new Spot(70, 11), new Spot(74, 9.2),
                new Spot(CASE, 8.6)), WALL).mesh(engine, BEHIND));
        made.add(ring(0, 1.4, BELL + 1.2, BELL - WALL));
        made.add(ring(19.5, 20.3, 13.1, 3.4));
        made.add(ring(CASE - 1.2, CASE, BACK, SHAFT + 0.4));
        for (final double along : new double[] {30, 40, 50, 60}) {
            made.add(ring(along, along + 0.8, 13.1 - (along - 30) * 0.03, 12));
        }
        made.add(shapes.drum(at(CASE - 8), at(LENGTH), SHAFT));
        made.addAll(pan());
        final double pad = 78.7;
        final double top = engine.y() - 8.2;
        made.add(shapes.box(new Vec3(engine.x(), (rest.y() + top) / 2, engine.z() - pad - 1.1), 8, top - rest.y(), 7));
        return shapes.joined(made);
    }

    /** The pan bolted up under it, and the case's rim it is bolted to. */
    private List<Mesh> pan() {
        final double middle = (PAN_FROM + PAN_TO) / 2;
        final double deep = FLOOR - RIM;
        final double half = PAN_WIDE / 2 - 1.2;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.box(under(0, RIM, middle), PAN_WIDE, 1, PAN_TO - PAN_FROM));
        made.add(shapes.box(under(0, FLOOR, middle), 2 * half, SHEET, PAN_TO - PAN_FROM - 2.4));
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(under(side * half, RIM + deep / 2, middle), SHEET, deep, PAN_TO - PAN_FROM - 2.4));
            made.add(shapes.box(under(0, RIM + deep / 2, middle + side * ((PAN_TO - PAN_FROM) / 2 - 1.2)), 2 * half,
                    deep, SHEET));
        }
        return made;
    }

    private Mesh ring(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(at((from + to) / 2), BEHIND, to - from, outer, inner, 32).mesh();
    }

    /** The place {@code along} behind the engine on the crank's line. */
    private Vec3 at(final double along) {
        return engine.plus(BEHIND.times(along));
    }

    private Vec3 under(final double across, final double down, final double along) {
        return at(along).plus(new Vec3(across, -down, 0));
    }
}
