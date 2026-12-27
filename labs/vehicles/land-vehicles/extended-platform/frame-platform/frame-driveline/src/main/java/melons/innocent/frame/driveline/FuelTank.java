package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.TankBracket;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Vessel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's fuel tank, behind the cab, held up against the frame's tongues by two steel straps along under it.
 * The heavy one's is {@link HeavyTank}.
 *
 * @param frame the frame it is in
 */
public record FuelTank(PickupFrame frame) {

    /** What it is called, and its straps. */
    public static final String NAME = "fuel tank";
    public static final String STRAPS = "fuel tank straps";
    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    /** How far over the rails' bottom its middle is. */
    private static final double MIDDLE = 7;
    private static final double STRAP = 3.5;
    private static final double STRAP_THICK = 0.2;

    /** Its outside and its wall. */
    public Vessel vessel() {
        return shell().vessel();
    }

    private TankShell shell() {
        return new TankShell(frame, new TankSize());
    }

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front top", held(0).point("tongue 1").at().plus(slung(0)));
        named.put("rear top", held(1).point("tongue 1").at().plus(slung(1)));
        return shell().part(named);
    }

    /** Its two straps, from the front brackets under it to the rear ones. */
    public Part straps() {
        final Shapes shapes = new Shapes(12);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final List<Mesh> made = new ArrayList<>();
        final int count = frame.underslung().tank().getFirst().outs().size();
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
            made.add(shapes.drum(front.plus(new Vec3(0, 0, -2 * off)), front.plus(new Vec3(0, 0, -2 * off - 0.9)),
                    0.9));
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
        return frame.underslung().tank().get(which);
    }

    private Part held(final int which) {
        return new Slung(frame).bracket(bracket(which));
    }

    /** Where that bracket's own frame is. */
    private Vec3 slung(final int which) {
        return new Slung(frame).at(bracket(which).crossmember());
    }
}
