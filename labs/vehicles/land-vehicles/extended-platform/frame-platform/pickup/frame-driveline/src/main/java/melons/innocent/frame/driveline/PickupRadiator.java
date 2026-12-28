package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.cooling.RadiatorSize;
import melons.innocent.extended.cooling.RadiatorSupport;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.model.CabArm;
import melons.innocent.frame.pickup.spec.BodyMount;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Connection;

import java.util.List;

/**
 * A pickup's radiator in what holds it up over the rails, it being wider than they are apart: a frame that stands on a
 * rubber on each rail's front body mount. The front of the body will be bolted to it.
 *
 * @param frame the frame it stands on
 */
record PickupRadiator(PickupFrame frame) {

    static final String MOUNT = "front body mount rubber";

    /** What holds it, the radiator in that a little ahead of its mounts. */
    RadiatorSupport support() {
        final BodyMount mount = frame.frontBodyMount();
        final CoolingSize sizes = new CoolingSize(frame.size());
        final RadiatorSize size = sizes.radiator();
        return new RadiatorSupport(new Radiator(new Vec3(0, mount.up() + sizes.support().under()
                + size.tankHigh() / 2, mount.along() + 1), false, size), sizes.support(),
                new Vec3(mount.out(), mount.up(), mount.along()));
    }

    /** How it is joined to what is {@code made} so far: its tanks are what the last of these is carried by. */
    List<Connection> joined(final InFrame made) {
        return support().joined(made.named(frame.frontBodyMount().name()), CabArm.TOP,
                support().mount(MOUNT, new ServiceParts.BodyMount()));
    }
}
