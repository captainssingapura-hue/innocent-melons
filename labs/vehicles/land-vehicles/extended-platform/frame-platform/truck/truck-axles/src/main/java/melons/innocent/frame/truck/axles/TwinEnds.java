package melons.innocent.frame.truck.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.DiscWheel;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.frame.axles.TwinWheels;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What is at each end of a truck's driven rear axle: its hub with the brake's disc, two wheels back to back on that
 * with their tyres, the shaft that turns it, and on the axle the caliper with its chamber, a long one, for the spring
 * that parks the truck is in it too.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record TwinEnds(TandemPoints points, Shapes shapes) {

    /** What its parts are called, after which axle's they are. */
    static final String HUB = "hub";
    static final String DISC = "brake disc";
    static final String CALIPER = "brake caliper";
    static final String CHAMBER = "brake chamber";
    static final String SHAFT = "axle shaft";
    /** All that goes round with the wheels. */
    static final List<String> TURNING = List.of(HUB, DISC, TwinWheels.INNER, TwinWheels.OUTER,
            TwinWheels.INNER_TYRE, TwinWheels.OUTER_TYRE, SHAFT);
    private static final Material STEEL = Material.STEEL;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final double OFF = 0.1;

    /** How they are joined to the {@code axle} and the {@code crown} wheel in it. */
    List<Connection> joined(final Part axle, final Part crown) {
        final TruckHub by = points.axle().hub().by();
        final AirBrake brake = points.axle().brake();
        final Part hub = part(HUB, Material.IRON, Group.CARRIERS, new AxleParts.WheelHub(),
                points.axle().hub().mesh(points.inner(), shapes), Map.entry("axle", points.hub()),
                Map.entry("disc", points.disc()), Map.entry("inner wheel", points.face()),
                Map.entry("outer wheel", points.between()), Map.entry("shaft", points.end()));
        final Part disc = part(DISC, Material.IRON, Group.BRAKES, new AxleParts.BrakeDisc(),
                brake.disc(points.disc(), by.seat() + points.axle().disc(), by.hat()),
                Map.entry("hub", points.disc()));
        final Vec3 on = brake.chamber(points.disc());
        final Part caliper = part(CALIPER, Material.IRON, Group.CALIPERS, new AxleParts.BrakeCaliper(),
                brake.caliper(points.disc(), shapes), Map.entry("axle", points.caliper()), Map.entry("chamber", on));
        final Part chamber = part(CHAMBER, STEEL, Group.CALIPERS, new AxleParts.BrakeChamber(),
                brake.chambered(on, shapes), Map.entry("caliper", on));
        final Part shaft = shaft();
        final List<Connection> all = new ArrayList<>(List.of(
                new Connection(hub.name(), axle, "hub, right", hub, "axle", Joining.HINGE),
                new Connection(disc.name(), hub, "disc", disc, "hub", Joining.BOLTED),
                new Connection(caliper.name(), axle, "caliper, right", caliper, "axle", Joining.BOLTED),
                new Connection(chamber.name(), caliper, "chamber", chamber, "caliper", Joining.BOLTED),
                new Connection(shaft.name(), hub, "shaft", shaft, "hub", Joining.BOLTED),
                new Connection(shaft.name() + ", gears", crown, "shaft, right", shaft, "gears", Joining.SPLINED)));
        all.addAll(new TwinWheels(points.called(), new DiscWheel(shapes, 0.9, points.axle().rim(), by.pilot() + 0.1,
                by.studs(), by.circle(), 1.3), by.face(), Material.ALUMINIUM, points.axle().tyre(),
                points.axle().ribs()).joined(hub, points.inner()));
        return all;
    }

    /** The shaft from the gears out through the arm, the spindle and the hub, and its flange. */
    private Part shaft() {
        final TandemAxle.Shaft by = points.axle().shaft();
        final FullFloat.Flanged flange = by.flange();
        final Vec3 from = points.at(by.inner(), 0, 0);
        final Vec3 on = points.end();
        final Vec3 end = on.plus(ACROSS.times(flange.thick()));
        final List<Mesh> made = new ArrayList<>(List.of(shapes.drum(from, on.plus(ACROSS.times(OFF)), by.round()),
                shapes.drum(on, end, flange.round())));
        for (int k = 0; k < flange.bolts(); k++) {
            final double turn = 2 * Math.PI * k / flange.bolts();
            final Vec3 at = end.plus(new Vec3(0, Math.cos(turn), Math.sin(turn)).times(flange.circle()));
            made.add(new Shapes(6).drum(at.minus(ACROSS.times(OFF)), at.plus(ACROSS.times(flange.high())),
                    flange.head()));
        }
        return part(SHAFT, STEEL, Group.DRIVELINE, new DriveParts.AxleShaft(), shapes.joined(made),
                Map.entry("gears", from), Map.entry("hub", on));
    }

    @SafeVarargs
    private Part part(final String name, final Material of, final Group group, final Leaf<?> kind, final Mesh form,
                      final Map.Entry<String, Vec3>... at) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Map.Entry<String, Vec3> one : at) {
            named.put(one.getKey(), one.getValue());
        }
        return new Making(new Made(of, of == Material.ALUMINIUM || of == Material.RUBBER)).part(points.called() + name,
                group, true, named, form).as(kind);
    }
}
