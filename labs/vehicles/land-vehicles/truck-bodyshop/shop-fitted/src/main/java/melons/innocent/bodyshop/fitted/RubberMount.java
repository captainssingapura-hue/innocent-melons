package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.MountParts;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A round of rubber between a ledge on a truck's frame and the foot of what stands on it, and the bolt up through all
 * three, said as the right one, in the truck's frame: whatever stands there, a cab or a body.
 *
 * @param of     what it is the mount of, as its parts are called by
 * @param ledge  over the hole in the ledge
 * @param under  how thick that is
 * @param foot   how high the foot's underside is
 * @param deep   how thick the foot is
 * @param rubber how far round the rubber is
 * @param bolt   how far round the bolt is
 * @param nut    whether that ends in a nut on the foot, or short of its top, screwed into it
 */
record RubberMount(String of, Vec3 ledge, double under, double foot, double deep, double rubber, double bolt,
                   boolean nut) {

    /** The points its parts meet at. */
    static final String LEDGE = "ledge";
    static final String TOP = "rubber's top";
    /** How much wider a hole is than the bolt, all round. */
    static final double LOOSE = 0.05;
    static final double GAP = 0.02;
    private static final int ROUND = 24;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How far short of the foot's top a bolt with no nut ends, and how far over its nut one with one does. */
    private static final double SHORT = 0.2;
    private static final double OVER = 0.3;
    /** The bolt's washer, its head and its nut: how far round each is for the bolt, and how deep. */
    private static final double WASHER = 2.2;
    private static final double WASHER_DEEP = 0.3;
    private static final double HEAD = 1.6;
    private static final double HEAD_DEEP = 1;

    /** The rubber, from the ledge up to the foot. */
    Part round() {
        final Vec3 high = up(foot);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(LEDGE, ledge);
        named.put(TOP, high);
        return new Making(new Made(Material.RUBBER, true)).part(of + " rubber", Group.UNDERBODY, true, named,
                new Sleeve(ledge.plus(high).times(0.5), UP, foot - ledge.y() - 2 * GAP, rubber, bolt + LOOSE, ROUND)
                        .mesh()).as(new MountParts.MountRubber());
    }

    /** The bolt, its head and its washer under the ledge. */
    Part through() {
        final double top = foot + deep + GAP;
        final Vec3 head = up(ledge.y() - under - GAP - WASHER_DEEP);
        final Shapes shapes = new Shapes(ROUND);
        final Shapes six = new Shapes(6);
        final List<Mesh> all = new ArrayList<>(List.of(shapes.drum(head, up(ends()), bolt),
                shapes.drum(head, head.plus(UP.times(WASHER_DEEP)), bolt * WASHER),
                six.drum(head.minus(UP.times(HEAD_DEEP)), head, bolt * HEAD)));
        if (nut) {
            all.add(shapes.drum(up(top), up(top + WASHER_DEEP), bolt * WASHER));
            all.add(six.drum(up(top + WASHER_DEEP), up(top + WASHER_DEEP + HEAD_DEEP), bolt * HEAD));
        }
        return new Making(new Made(Material.STEEL, false)).part(of + " bolt", Group.UNDERBODY, true,
                Collections.singletonMap(TOP, up(foot)), shapes.joined(all)).as(new MountParts.MountBolt());
    }

    /** How long the bolt is, under its head. */
    double bolted() {
        return ends() - ledge.y() + under + GAP + WASHER_DEEP;
    }

    private double ends() {
        return nut ? foot + deep + GAP + WASHER_DEEP + HEAD_DEEP + OVER : foot + deep - SHORT;
    }

    private Vec3 up(final double high) {
        return new Vec3(ledge.x(), high, ledge.z());
    }
}
