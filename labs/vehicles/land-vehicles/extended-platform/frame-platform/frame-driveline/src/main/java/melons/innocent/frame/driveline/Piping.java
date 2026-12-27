package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.RodHook;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What any exhaust under a frame is put together from: its bent pipes, the flanges on them, and the rubbers it hangs by
 * from the frame's hooks.
 *
 * @param frame the frame
 * @param wall  how thick its pipes' walls are
 * @param round how many points round they are drawn in
 */
record Piping(PickupFrame frame, double wall, int round) {

    /** What a rubber is called, after which one it is; the pins in it, how far round. */
    static final String RUBBER = " exhaust rubber";
    static final double PIN = 0.55;
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    /** How far over a rubber's lower pin its upper one is; how thick it is. */
    private static final double HUNG = 5;
    private static final double SOFT_THICK = 2.2;

    /** A pipe {@code out} round, its straight runs meeting at {@code corners}, bent as round as {@code bent}. */
    Mesh pipe(final List<Vec3> corners, final double out, final double bent) {
        return new BentPipe(new Bends(corners, bent).course(), out, wall, round).mesh();
    }

    /** A flange round a pipe {@code out} round, from {@code at} on {@code way}. */
    Mesh ring(final Vec3 at, final Vec3 way, final double out) {
        return new Sleeve(at.plus(way.times(0.4)), way, 0.8, out + 1.4, out, round).mesh();
    }

    /** The rubber called {@code which} on {@code hook}. */
    Part rubber(final String which, final RodHook hook) {
        final Vec3 pin = pin(hook);
        final Vec3 up = new Vec3(0, HUNG, 0);
        final Outlines outlines = new Outlines(round);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("hook", pin.plus(up));
        named.put("pipe", pin);
        return SOFT.part(which + RUBBER, Group.EXHAUST, false, named, new Plate(
                outlines.slot(new Spot(0, 0), HUNG + 3, 3), List.of(outlines.circle(new Spot(-HUNG / 2, 0), PIN + 0.05),
                outlines.circle(new Spot(HUNG / 2, 0), PIN + 0.05)), pin.plus(up.times(0.5)), new Vec3(0, 1, 0),
                new Vec3(0, 0, 1), SOFT_THICK).mesh()).as(new ServiceParts.ExhaustRubber());
    }

    /** Where {@code hook}'s rubber holds what hangs from it: under the hook's pin. */
    Vec3 pin(final RodHook hook) {
        final Slung slung = new Slung(frame);
        return slung.hook(hook).point(Slung.PIN).at().plus(slung.at(hook.crossmember())).minus(new Vec3(0, HUNG, 0));
    }
}
