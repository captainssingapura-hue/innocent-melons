package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Lathed;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What takes a full floating live axle's turning from its gears to its wheels: a shaft each side, the two alike, from
 * the gears out through the tube, the wheel's carrier and the hub, to a flange bolted on the hub's face. Their splines
 * are not drawn.
 *
 * @param points the axle's points
 * @param size   how big they are
 * @param shapes what they are shaped with
 */
record FloatingShafts(LeafPoints points, FullFloat size, Shapes shapes) {

    /** What they are called. */
    static final String NAME = "rear axle shaft";
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** What the shaft stands off the hub it widens in. */
    private static final double OFF = 0.1;

    /** The one on the right. */
    Part shaft() {
        final Vec3 from = points.middle().plus(ACROSS.times(size.inner()));
        final Vec3 face = points.hubFace();
        final FullFloat.Flanged flange = size.flange();
        final Vec3 end = face.plus(ACROSS.times(flange.thick()));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("gears", from);
        named.put("hub", face);
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.drum(from, face.plus(ACROSS.times(OFF)), size.round()),
                widened(face),
                shapes.drum(face, end, flange.round())));
        for (int k = 0; k < flange.bolts(); k++) {
            final double turn = 2 * Math.PI * k / flange.bolts();
            final Vec3 at = end.plus(new Vec3(0, Math.cos(turn), Math.sin(turn)).times(flange.circle()));
            made.add(new Shapes(6).drum(at.minus(ACROSS.times(OFF)), at.plus(ACROSS.times(flange.high())),
                    flange.head()));
        }
        return STEEL.part(NAME, Group.DRIVELINE, true, named, shapes.joined(made)).as(new DriveParts.AxleShaft());
    }

    /** Where it widens into its flange, in the hub's mouth. */
    private Mesh widened(final Vec3 face) {
        final double deep = size.bore().deep() - OFF;
        final double inside = size.round() - OFF;
        return new Lathed(face, ACROSS, List.of(new Spot(-deep, inside), new Spot(-deep, size.round() + 0.02),
                new Spot(OFF, size.bore().seat() - OFF), new Spot(OFF, inside)), shapes.round()).mesh();
    }

    /** How they and their gears are joined to the {@code axle} and its wheels' {@code hub}. */
    List<Connection> joined(final Part axle, final Part hub) {
        final AxleGears gears = new AxleGears(points.geared(size), shapes);
        final Part crown = gears.crown();
        final Part shaft = shaft();
        final List<Connection> joined = new ArrayList<>(gears.joined(axle, gears.pinion(), crown));
        joined.add(new Connection(NAME, hub, "wheel", shaft, "hub", Joining.BOLTED));
        joined.add(new Connection(NAME + ", gears", crown, gears.shaft(1), shaft, "gears", Joining.SPLINED));
        return joined;
    }
}
