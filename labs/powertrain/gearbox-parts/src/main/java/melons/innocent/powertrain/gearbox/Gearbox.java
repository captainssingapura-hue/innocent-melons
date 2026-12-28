package melons.innocent.powertrain.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Casing;
import melons.innocent.parts.forms.Lathed;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.GearboxParts;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An automatic gearbox, lengthwise behind its engine: one casting, its bell round the torque converter, its case
 * narrowing behind, its pan of oil under it, and the pad it rests on near its back; its output shaft standing out of
 * it. The gears, the clutches and the pump in it are not drawn.
 *
 * @param engine where it is bolted to the engine, on the crank's line
 * @param rest   the middle of what it rests on; said, as all of it is, with the crank level
 * @param size   how big it is
 * @param shapes what it is shaped with
 */
public record Gearbox(Vec3 engine, Vec3 rest, GearboxSize size, Shapes shapes) {

    private static final Vec3 BEHIND = new Vec3(0, 0, -1);
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final double WALL = 0.6;
    private static final double SHEET = 0.3;
    private static final double BORE = 0.5;

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("engine", engine);
        named.put("converter", at(1.5));
        named.put("rest", rest);
        named.put("transfer case", at(size.length()));
        return CAST.part("gearbox", Group.DRIVELINE, false, named, form()).as(new GearboxParts.AutomaticGearbox());
    }

    /** The torque converter in its bell, turned by the engine's flywheel. */
    public Part converter() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front", at(1.5));
        return STEEL.part("torque converter", Group.DRIVELINE, false, named, converting(size.converter()))
                .as(new GearboxParts.TorqueConverter());
    }

    /** Its shell, and the hub behind that turns the pump. */
    private Mesh converting(final GearboxSize.Converter is) {
        final double wall = is.wall();
        return new Lathed(at(0), BEHIND, List.of(new Spot(1.5, BORE), new Spot(1.5, is.round() - 1),
                new Spot(is.ahead(), is.round()), new Spot(is.behind(), is.round()),
                new Spot(is.to(), is.round() - 2.5), new Spot(is.to(), 2.6), new Spot(is.hub(), 2.6),
                new Spot(is.hub(), BORE), new Spot(is.to() - wall, BORE),
                new Spot(is.to() - wall, is.round() - 2.5 - wall), new Spot(is.behind(), is.round() - wall),
                new Spot(is.ahead(), is.round() - wall), new Spot(1.5 + wall, is.round() - 1 - wall),
                new Spot(1.5 + wall, BORE)), 32).mesh();
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>();
        made.add(new Casing(size.casing(), WALL).mesh(engine, BEHIND));
        made.add(ring(0, 1.4, size.bell() + 1.2, size.bell() - WALL));
        made.add(ring(size.bulkhead(), size.bulkhead() + 0.8, size.ribs(), size.shaft() + 1.2));
        made.add(ring(size.length() - 1.2, size.length(), size.back(), size.shaft() + 0.4));
        for (final double along : new double[] {30, 40, 50, 60}) {
            made.add(ring(along, along + 0.8, size.ribs() - (along - 30) * 0.03, size.ribs() - 1.1));
        }
        made.add(shapes.drum(at(size.length() - 8), at(size.out()), size.shaft()));
        made.addAll(pan());
        final double pad = 78.7;
        final double top = engine.y() - size.pad();
        made.add(shapes.box(new Vec3(engine.x(), (rest.y() + top) / 2, engine.z() - pad - 1.1), 8, top - rest.y(), 7));
        return shapes.joined(made);
    }

    /** The pan bolted up under it, and the case's rim it is bolted to. */
    private List<Mesh> pan() {
        final GearboxSize.Pan pan = size.pan();
        final double longer = pan.to() - pan.from();
        final double middle = (pan.from() + pan.to()) / 2;
        final double deep = pan.floor() - pan.rim();
        final double half = pan.wide() / 2 - 1.2;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.box(under(0, pan.rim(), middle), pan.wide(), 1, longer));
        made.add(shapes.box(under(0, pan.floor(), middle), 2 * half, SHEET, longer - 2.4));
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(under(side * half, pan.rim() + deep / 2, middle), SHEET, deep, longer - 2.4));
            made.add(shapes.box(under(0, pan.rim() + deep / 2, middle + side * (longer / 2 - 1.2)), 2 * half,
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
