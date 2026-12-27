package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.MountParts;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.extended.corner.Making;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.LedgeBracket;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a cab is held by ahead, between the frame's bracket and its floor rail, said as the right one: a rubber mount on
 * the bracket's ledge, and the cab's foot on that.
 *
 * @param frame  the truck's frame
 * @param stance how the cab stands on it
 */
record FrontMount(TruckFrame frame, CabStance stance) {

    /** The point the cab is met at. */
    static final String CAB = "cab";
    private static final int ROUND = 24;

    /** The rubber and its bolt. */
    RubberMount mount() {
        return new RubberMount("cab mount", ledge(), frame.thick().of(new FrameParts.CabMount()), foot(0).y(),
                stance.foot().thick(), stance.rubber(), stance.bolt(), false);
    }

    /** The cab's foot. */
    Part foot() {
        final CabStance.Foot is = stance.foot();
        final Vec3 at = foot(0);
        final double wide = is.wide() / 2;
        final double along = is.along() / 2;
        final double thick = is.thick() - RubberMount.GAP;
        final Mesh form = new Plate(List.of(new Spot(-wide, -along), new Spot(wide, -along), new Spot(wide, along),
                new Spot(-wide, along)), List.of(new Outlines(ROUND).circle(new Spot(0, 0), stance.bolt()
                + RubberMount.LOOSE)), at.plus(new Vec3(0, thick / 2, 0)), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                thick).mesh();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(RubberMount.TOP, at);
        named.put(CAB, foot(is.thick()));
        return new Making(new Made(Material.STEEL, false)).part("cab foot", Group.UNDERBODY, true, named, form)
                .as(new MountParts.MountFoot());
    }

    /** Over the hole in the bracket's ledge. */
    private Vec3 ledge() {
        final LedgeBracket on = frame.cab().front();
        return new Vec3(frame.across().at(on.along()).far() + on.bolt(), on.top(), on.along());
    }

    /** {@code over} the foot's underside. */
    private Vec3 foot(final double over) {
        return new Vec3(ledge().x(), stance.under() - stance.foot().thick() + over, ledge().z());
    }
}
