package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * What a picture reads of a drive off the road, between its last two steps, as a value its steps after do not change.
 *
 * @param camera the camera following the car
 * @param foot   the ground under it
 * @param motion how it moves
 * @param cars   the cars on the card, once there is one
 * @param car    which of them it is
 * @param it     the car as it is drawn
 * @param view   where it is seen from
 * @param now    the car at its last step, for what is read of it
 * @param laps   how long it takes round the course that it is on, if it is on one
 * @param high   how high it is over what is under it, in metres
 * @param dash   the dashboard before whoever drives it, while the run stands still
 */
record RoughPicture(Camera camera, Vec3 foot, Optional<Motion> motion, Optional<OnCard> cars, Driveable car,
                    RoughShown it, View view, Underway now, Optional<Laps> laps, double high, Optional<Dash.Shown> dash)
        implements Pictured {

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
        cars.ifPresent(all -> all.drawn(car, pass, camera, it, view));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        if (dash.isPresent() && cars.isPresent()) {
            cars.get().dash(dash.get(), pass, over);
        } else {
            now.read(pass, over, view, laps, high);
        }
    }
}
