package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.List;
import java.util.Optional;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Why;
import melons.innocent.core.motion.Motion;

/**
 * What a picture reads of the drive, between its last two steps, as a value its steps after do not change: the camera,
 * the ground under the car, the car as it is drawn then, and its readout, of the car at its last step.
 *
 * @param camera  the camera following the car
 * @param foot    the ground under it
 * @param motion  how it moves
 * @param car     the car on the card, once it is put there
 * @param it      the car as it is drawn
 * @param readout what the driver reads
 * @param now     the car at its last step
 * @param why     what its engine worked out at that step
 * @param where   where on the road it is
 */
record CarPicture(Camera camera, Vec3 foot, Optional<Motion> motion, Optional<CarSeen> car, CarShown it,
                  CarReadout readout, Gripped now, Why why, String where) implements Pictured {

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
        car.ifPresent(drawn -> drawn.drawn(pass, camera, it));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        readout.drawn(pass, over, now, why, where);
    }
}
