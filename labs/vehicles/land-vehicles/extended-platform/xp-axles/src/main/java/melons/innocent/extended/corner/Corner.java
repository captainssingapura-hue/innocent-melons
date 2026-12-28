package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Section;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A corner's wheel end, front or rear, inside the wheel: the wheel's carrier, cast, tall, inboard of the hub, a boss
 * where each link meets it and the caliper's mount behind; the hub, turning in the carrier on its bearing, its flange
 * for the wheel outboard; the brake's disc on the hub's flange, inside the rim; and the caliper, bolted to the
 * carrier, astride the disc behind the axle.
 *
 * @param points the corner's points
 * @param shapes what it is shaped with
 * @param inside how far the wheel's barrel is inside, from the axle: what its brake must keep inside
 * @param brake  its brake
 * @param flange its hub
 */
public record Corner(WheelEnd points, Shapes shapes, double inside, Brake brake, Hub flange) {

    /** What its parts are made of, and whether they are bare. */
    private static final Making CARRIER_MADE = new Making(new Made(Material.ALUMINIUM, true));
    private static final Making HUB_MADE = new Making(new Made(Material.STEEL, true));
    private static final Making DISC_MADE = new Making(new Made(Material.IRON, true));
    private static final Making CALIPER_MADE = new Making(new Made(Material.ALUMINIUM, false));

    /** The carrier's arms, forged slim or cast stouter; its caliper's boss; how many points round. */
    private static final Section FORGED_ARM = new Section(3.4, 4.2, 2.6);
    private static final Section CAST_ARM = new Section(4.2, 4.8, 3);
    private static final int ROUND = 24;
    /** The brake's shield, pressed steel: how far out past the disc and in round the ring, its gap at the caliper. */
    private static final Making SHIELD_MADE = new Making(new Made(Material.STEEL, false));
    private static final double SHIELD_PAST = 1.5;
    private static final double SHIELD_IN = 8;
    private static final double SHIELD_GAP = 40;
    /** How far round a bigger hub its hole is. */
    private static final double SHIELD_ROUND = 0.2;
    /** How far off the wheel's barrel it is kept, its disc nearly filling the wheel. */
    private static final double SHIELD_CLEAR = 0.4;

    /** One with a large car's brake and hub. */
    public Corner(final WheelEnd points, final Shapes shapes, final double inside) {
        this(points, shapes, inside, new BlockBrake(), new Hub());
    }

    /** The wheel's carrier. */
    public Part carrier() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("hub", points.hub());
        named.putAll(points.carried());
        named.put("caliper", points.caliper());
        final Section arm = points.forged() ? FORGED_ARM : CAST_ARM;
        return CARRIER_MADE.part(points.called() + "wheel carrier", Group.CARRIERS, true, named,
                new CarrierForm(points, arm, ROUND).mesh()).as(new AxleParts.WheelCarrier());
    }

    /** The hub, from the carrier out to its flange. */
    public Part hub() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("carrier", points.hub());
        named.put("disc", points.disc());
        named.put("wheel", points.hubFace());
        return HUB_MADE.part(points.called() + "hub", Group.CARRIERS, true, named,
                flange.mesh(points.hub(), points.hubFace(), shapes)).as(new AxleParts.WheelHub());
    }

    /** The brake's disc, on the hub's flange. */
    public Part disc() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("hub", points.disc());
        return DISC_MADE.part(points.called() + "brake disc", Group.BRAKES, true, named,
                brake.disc(points.disc(), round(), shapes)).as(new AxleParts.BrakeDisc());
    }

    /**
     * The brake's shield, pressed steel, between the carrier and the disc: a ring of sheet from round the carrier's
     * ring out past the disc, open where the caliper sits.
     */
    public Part shield() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("carrier", points.hub());
        final Vec3 at = points.disc().minus(new Vec3(brake.shielded(), 0, 0));
        final Vec3 off = points.caliper().minus(points.wheel());
        final double gap = Math.toDegrees(Math.atan2(off.y(), off.z()));
        final List<Spot> outline = new ArrayList<>();
        final double past = Math.min(round() + SHIELD_PAST, inside - SHIELD_CLEAR);
        final double in = Math.max(SHIELD_IN, flange.round() + SHIELD_ROUND);
        final int steps = 36;
        for (int k = 0; k <= steps; k++) {
            final double a = Math.toRadians(gap + SHIELD_GAP + (360 - 2 * SHIELD_GAP) * k / steps);
            outline.add(new Spot(past * Math.cos(a), past * Math.sin(a)));
        }
        for (int k = steps; k >= 0; k--) {
            final double a = Math.toRadians(gap + SHIELD_GAP + (360 - 2 * SHIELD_GAP) * k / steps);
            outline.add(new Spot(in * Math.cos(a), in * Math.sin(a)));
        }
        return SHIELD_MADE.part(points.called() + "brake shield", Group.BRAKES, true, named,
                new Plate(outline, List.of(), new Vec3(at.x(), points.wheel().y(), points.wheel().z()),
                        new Vec3(0, 0, 1), new Vec3(0, 1, 0), 0.15).mesh()).as(new AxleParts.BrakeShield());
    }

    /** How far round the disc is, in this wheel. */
    private double round() {
        return brake.round(inside);
    }

    /** The caliper, astride the disc behind the axle. */
    public Part caliper() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("carrier", points.caliper());
        return CALIPER_MADE.part(points.called() + "brake caliper", Group.CALIPERS, true, named,
                brake.caliper(points, round(), shapes)).as(new AxleParts.BrakeCaliper());
    }
}
