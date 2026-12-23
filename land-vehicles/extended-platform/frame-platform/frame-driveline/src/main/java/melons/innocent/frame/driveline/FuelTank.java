package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.Vessel;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.TankBracket;
import melons.innocent.frame.spec.Underslung;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's fuel tank: blow-moulded in plastic, hollow, on the left between the rail and the propeller shaft,
 * behind the cab; narrower behind, where the rail comes in. Held up against the frame's tongues by two steel straps
 * under it. On its top its pump's flange and a stub for the filler's hose, which is not made. Every size chosen, to
 * hold what the light pickup's middle one does, some 98 litres.
 *
 * @param frame the frame it is in
 */
public record FuelTank(PickupFrame frame) {

    /** What it is called, and its straps. */
    public static final String NAME = "fuel tank";
    public static final String STRAPS = "fuel tank straps";
    private static final Making MOULDED = new Making(new Made(Material.PLASTIC, true));
    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final double WALL = 0.6;
    /** How square it is; how far over the rails' bottom its middle is. */
    private static final double SQUARE = 6;
    private static final double MIDDLE = 7;
    private static final double STRAP = 3.5;
    private static final double STRAP_THICK = 0.2;

    /** Its outside and its wall. */
    public Vessel vessel() {
        final List<Vec3> through = List.of(at(-28.5, 159), at(-28.5, 155.5), at(-28.5, 150.5), at(-28.5, 85),
                at(-27.5, 69.5), at(-26.5, 58.5), at(-26.5, 54.5));
        final List<Section> sections = List.of(new Section(32, 23, SQUARE), new Section(38, 29.4, SQUARE),
                new Section(39, 30, SQUARE), new Section(39, 30, SQUARE), new Section(33.5, 30, SQUARE),
                new Section(30, 29.4, SQUARE), new Section(24, 23, SQUARE));
        return new Vessel(new Course(through, 1), sections, WALL, 48);
    }

    /** It. */
    public Part part() {
        final Shapes shapes = new Shapes(24);
        final double top = frame.ground() + MIDDLE + 15;
        final Vec3 pump = new Vec3(-28, top - 0.1, 118 - frame.wheelbase());
        final Vec3 filler = new Vec3(-34, top - 0.6, 78 - frame.wheelbase());
        final Vec3 up = new Vec3(0, 1, 0);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front top", held(0).point("tongue 1").at().plus(slung(0)));
        named.put("rear top", held(1).point("tongue 1").at().plus(slung(1)));
        return MOULDED.part(NAME, Group.FUEL, false, named, shapes.joined(List.of(vessel().mesh(),
                shapes.drum(pump, pump.plus(up.times(1)), 7), shapes.drum(pump, pump.plus(up.times(2)), 4.5),
                shapes.drum(filler, filler.plus(new Vec3(-1, 4, 0)), 2.4)))).as(new ServiceParts.FuelTank());
    }

    /** Its two straps, from the front brackets under it to the rear ones. */
    public Part straps() {
        final Shapes shapes = new Shapes(12);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final List<Mesh> made = new ArrayList<>();
        final int count = new Underslung(frame).tank().getFirst().outs().size();
        for (int k = 1; k <= count; k++) {
            final Vec3 front = held(0).point("strap " + k).at().plus(slung(0));
            final Vec3 rear = held(1).point("strap " + k).at().plus(slung(1));
            named.putIfAbsent("front", front);
            named.putIfAbsent("rear", rear);
            final double off = STRAP_THICK / 2 + 0.05;
            final double under = frame.ground() + MIDDLE - 15 - off;
            final Course course = new Bends(List.of(front.plus(new Vec3(0, 1.5, -off)),
                    front.plus(new Vec3(0, -4, -off)), new Vec3(front.x(), under + 2, front.z() - 1),
                    new Vec3(front.x(), under, front.z() - 4), new Vec3(front.x(), under, rear.z() + 9),
                    new Vec3(rear.x(), under + 4, rear.z() + 2), rear.plus(new Vec3(0, -4, off)),
                    rear.plus(new Vec3(0, 1.5, off))), 4).course();
            final List<Spot> section = List.of(new Spot(-STRAP / 2, -STRAP_THICK / 2), new Spot(STRAP / 2,
                    -STRAP_THICK / 2), new Spot(STRAP / 2, STRAP_THICK / 2), new Spot(-STRAP / 2, STRAP_THICK / 2));
            made.add(new Profiled(course, course.through().stream().map(p -> section).toList(),
                    new Vec3(1, 0, 0)).mesh());
            made.add(shapes.drum(front.plus(new Vec3(0, 0, -2 * off)), front.plus(new Vec3(0, 0, -2 * off - 0.9)), 0.9));
            made.add(shapes.drum(rear.plus(new Vec3(0, 0, 2 * off)), rear.plus(new Vec3(0, 0, 2 * off + 0.9)), 0.9));
        }
        return STEEL.part(STRAPS, Group.FUEL, false, named, shapes.joined(made)).as(new ServiceParts.FuelTankStraps());
    }

    /** How they are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part tank = part();
        final Part straps = straps();
        final Part front = made.named(bracket(0).name());
        final Part rear = made.named(bracket(1).name());
        return List.of(new Connection(NAME + ", front", front, "tongue 1", tank, "front top", Joining.SEATED),
                new Connection(NAME + ", rear", rear, "tongue 1", tank, "rear top", Joining.SEATED),
                new Connection(STRAPS + ", front", front, "strap 1", straps, "front", Joining.BOLTED),
                new Connection(STRAPS + ", rear", rear, "strap 1", straps, "rear", Joining.BOLTED));
    }

    private TankBracket bracket(final int which) {
        return new Underslung(frame).tank().get(which);
    }

    private Part held(final int which) {
        return new Slung(frame).bracket(bracket(which));
    }

    /** Where that bracket's own frame is. */
    private Vec3 slung(final int which) {
        return new Slung(frame).at(bracket(which).crossmember());
    }

    /** The place {@code out} to the right, on its middle's height, {@code ahead} of the rear axle. */
    private Vec3 at(final double out, final double ahead) {
        return new Vec3(out, frame.ground() + MIDDLE, ahead - frame.wheelbase());
    }
}
