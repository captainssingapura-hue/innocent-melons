package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * What a picture reads of the ride, between its last two steps, as a value its steps after do not change: the
 * camera following the rider and the ground under it, worked out as the ride was held; the motorcycle as it is drawn
 * then, with its rider, the rider's head left out in the view from its own eyes but for the rays' gathering; and its
 * readout, of the machine at its last step.
 *
 * @param camera  the camera following the rider
 * @param foot    the ground under the machine
 * @param motion  how it moves
 * @param bike    the motorcycle on the card, once it is put there
 * @param it      the motorcycle as it is drawn
 * @param aboard  the rider on board
 * @param own     whether the view is from the rider's own eyes
 * @param readout what the rider reads
 * @param now     the machine at its last step
 * @param where   where on the road it is
 * @param self    whether the rider rides it by itself
 */
record RiddenPicture(Camera camera, Vec3 foot, Optional<Motion> motion, Optional<Seen> bike, Shown it, Aboard aboard,
                     boolean own, Readout readout, Balanced now, String where, boolean self) implements Pictured {

    @Override
    public List<Courier.Placed> figures() {
        return List.of();
    }

    @Override
    public List<Courier.Placed> seen() {
        return List.of();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        bike.ifPresent(drawn -> drawn.drawn(pass, camera, it, aboard, own && !pass.gathers()));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        readout.drawn(pass, over, now, where, self, aboard.waits());
    }
}
