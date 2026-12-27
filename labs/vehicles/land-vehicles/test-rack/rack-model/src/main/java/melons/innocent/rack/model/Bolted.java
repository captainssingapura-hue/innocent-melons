package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.rack.existences.RackParts;
import melons.innocent.rack.spec.Bed;
import melons.innocent.rack.spec.Saddle;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A saddle bolted down on the bed, on the right: a plate with a slot across it ahead of what stands on it and another
 * behind, and a bolt wherever one of them crosses one of the bed's.
 *
 * @param name   what stands on it
 * @param bed    the bed
 * @param saddle the saddle's figures
 * @param out    how far out its middle is
 * @param along  where it is along the vehicle
 */
record Bolted(String name, Bed bed, Saddle saddle, double out, double along) {

    /** Its slots: how far in from its ends, how far from its sides they stop, how wide. */
    private static final double IN = 5;
    private static final double SIDE = 3;
    private static final double SLOT = 2.6;
    /** A bolt; its head, down in the bed; its nut and the washer under it. */
    private static final double BOLT = 1;
    private static final double HEAD = 1.9;
    private static final double HEAD_HIGH = 1.8;
    private static final double NUT = 1.7;
    private static final double NUT_HIGH = 1.6;
    private static final double WASHER = 2.3;
    private static final double WASHER_THICK = 0.3;
    private static final double OVER = 0.6;
    private static final int HEXAGON = 6;
    private static final int ROUND = 24;

    /** The bed's point it stands on. */
    String on() {
        return name + ", right";
    }

    /** Where that is, and the left one. */
    Map<String, Vec3> points() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(on(), foot());
        named.put(name + ", left", new Vec3(-out, bed.high(), along));
        return named;
    }

    /** Its top's middle, where what it carries stands. */
    Vec3 top() {
        return foot().plus(new Vec3(0, saddle.thick(), 0));
    }

    private Vec3 foot() {
        return new Vec3(out, bed.high(), along);
    }

    /** How it is joined to {@code base}, the bed: first the saddle, then its bolts. */
    List<Connection> joined(final Part base) {
        final Part plate = plate();
        return List.of(new Connection(plate.name() + " on the bed", base, on(), plate, "under", Joining.SEATED),
                new Connection(name + " slot bolts", plate, "under", bolts(), "under", Joining.BOLTED));
    }

    private Part plate() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("under", foot());
        named.put("top", top());
        final double x = saddle.wide() / 2;
        final double z = saddle.length() / 2;
        final Outlines drawn = new Outlines(ROUND);
        final Mesh form = new Plate(List.of(new Spot(-x, -z), new Spot(x, -z), new Spot(x, z), new Spot(-x, z)),
                List.of(drawn.slot(new Spot(0, z - IN), saddle.wide() - 2 * SIDE, SLOT),
                        drawn.slot(new Spot(0, IN - z), saddle.wide() - 2 * SIDE, SLOT)),
                foot().plus(new Vec3(0, saddle.thick() / 2, 0)), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                saddle.thick()).mesh();
        return new Making(new Made(Material.STEEL, false)).part(name + " saddle", Group.RACK, true, named, form)
                .as(new RackParts.Saddle());
    }

    private Part bolts() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("under", foot());
        final List<Mesh> made = new ArrayList<>();
        for (final double slot : bed.under(out, saddle.wide())) {
            for (final int end : List.of(1, -1)) {
                made.addAll(bolt(new Vec3(slot, bed.high(), along + end * (saddle.length() / 2 - IN))));
            }
        }
        return new Making(new Made(Material.STEEL, true)).part(name + " slot bolts", Group.RACK, true, named,
                new Shapes(ROUND).joined(made)).as(new RackParts.SlotBolts());
    }

    /** One up through the bed's top at {@code at}. */
    private List<Mesh> bolt(final Vec3 at) {
        final Shapes round = new Shapes(ROUND);
        final Shapes hexagon = new Shapes(HEXAGON);
        final double head = -BedPart.NECK_DEEP;
        final double top = saddle.thick();
        return List.of(round.box(up(at, head - HEAD_HIGH / 2 - 0.05), 2 * HEAD, HEAD_HIGH, 2 * HEAD),
                round.drum(up(at, head - 0.05), up(at, top), BOLT),
                round.drum(up(at, top), up(at, top + WASHER_THICK), WASHER),
                hexagon.drum(up(at, top + WASHER_THICK), up(at, top + WASHER_THICK + NUT_HIGH), NUT),
                round.drum(up(at, top + WASHER_THICK + NUT_HIGH), up(at, top + WASHER_THICK + NUT_HIGH + OVER), BOLT));
    }

    private Vec3 up(final Vec3 at, final double by) {
        return at.plus(new Vec3(0, by, 0));
    }
}
