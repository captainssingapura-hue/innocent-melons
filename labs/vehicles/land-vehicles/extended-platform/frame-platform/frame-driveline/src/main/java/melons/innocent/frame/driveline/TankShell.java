package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Vessel;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * A fuel tank, blow-moulded in plastic, hollow, on the left between a frame's rail and the propeller shaft; on its top
 * its pump's flange and a stub for the filler's hose, which is not made.
 *
 * @param frame the frame it is in
 * @param size  how big it is
 */
record TankShell(PickupFrame frame, TankSize size) {

    /** Its outside and its wall. */
    Vessel vessel() {
        return new Vessel(new Course(size.cuts().stream().map(this::middle).toList(), 1),
                size.cuts().stream().map(TankSize.Cut::across).toList(), size.wall(), 48);
    }

    /** It, its points {@code named}. */
    Part part(final Map<String, Vec3> named) {
        final Shapes shapes = new Shapes(24);
        final Vec3 pump = top(size.pump(), 0.1);
        final Vec3 filler = top(size.filler(), 0.6);
        final Vec3 up = new Vec3(0, 1, 0);
        return new Making(new Made(Material.PLASTIC, true)).part(FuelTank.NAME, Group.FUEL, false, named,
                shapes.joined(List.of(vessel().mesh(), shapes.drum(pump, pump.plus(up.times(1)), 7),
                        shapes.drum(pump, pump.plus(up.times(2)), 4.5),
                        shapes.drum(filler, filler.plus(new Vec3(-1, 4, 0)), 2.4)))).as(new ServiceParts.FuelTank());
    }

    /** The place on its top at {@code at}, {@code in} into it. */
    private Vec3 top(final Spot at, final double in) {
        final TankSize.Cut near = size.cuts().stream()
                .min(Comparator.comparingDouble(c -> Math.abs(c.along() - at.v()))).orElseThrow();
        return new Vec3(at.u(), frame.ground() + near.up() + near.across().high() / 2 - in,
                at.v() - frame.wheelbase());
    }

    private Vec3 middle(final TankSize.Cut cut) {
        return new Vec3(cut.out(), frame.ground() + cut.up(), cut.along() - frame.wheelbase());
    }
}
