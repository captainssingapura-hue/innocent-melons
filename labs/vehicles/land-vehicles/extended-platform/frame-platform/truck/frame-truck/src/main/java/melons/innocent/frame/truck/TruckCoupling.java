package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.coupling.FifthWheelCoupling;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.CouplingAngle;
import melons.innocent.frame.truck.model.CouplingPlate;
import melons.innocent.frame.truck.spec.CouplingMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What a truck draws its trailer by: a fifth wheel that stays where it is bolted, on the plate across the rails. One
 * with a single driven axle has none: where it would be is not worked out.
 *
 * @param frame the frame it is on
 */
public record TruckCoupling(TruckFrame frame) {

    /** The fifth wheel, where there is one. */
    public Optional<FifthWheelCoupling> fifthWheel() {
        return frame.coupling().map(by -> new FifthWheelCoupling(new Vec3(0, frame.ground() + frame.rail().high()
                + by.high(), by.pin()), plate(by).top()));
    }

    /** How all of it is joined to the truck {@code made} so far. */
    List<Connection> joined(final Platform made) {
        final List<Connection> joined = new ArrayList<>();
        frame.coupling().ifPresent(by -> {
            final FifthWheelCoupling wheel = fifthWheel().orElseThrow();
            final Part angle = new InFrame(made).named(CouplingMounts.ANGLE);
            final Part plate = plate(by).part(wheel.stands());
            joined.add(new Connection("coupling plate on its angles", angle, CouplingAngle.TOP, plate,
                    CouplingPlate.ANGLE + ", right", Joining.BOLTED));
            joined.addAll(wheel.on(plate, CouplingPlate.STOOD + ", right"));
        });
        return joined;
    }

    private CouplingPlate plate(final CouplingMounts by) {
        return new CouplingPlate(frame, by);
    }
}
