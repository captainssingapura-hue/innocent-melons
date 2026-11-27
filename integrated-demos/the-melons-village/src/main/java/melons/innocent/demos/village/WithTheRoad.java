package melons.innocent.demos.village;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * The village with the road works' elevated road standing beside it: the village as it is, and the road drawn
 * after it. What is in the way is the village's, as the old engine has it; the road is not in it, being the
 * core's own objects, so only the core's walker meets the road.
 *
 * @param village the village
 * @param road    the road
 */
record WithTheRoad(Place village, Place road) implements Place {

    @Override
    public Obstacles inTheWay() {
        return village.inTheWay();
    }

    @Override
    public boolean onTheFlat() {
        return village.onTheFlat();
    }

    @Override
    public void readied(final Camera camera) {
        village.readied(camera);
    }

    @Override
    public List<Dial> dials() {
        return village.dials();
    }

    @Override
    public void moving(final Motion observer) {
        village.moving(observer);
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return village.rearranged();
    }

    @Override
    public boolean settled() {
        return village.settled();
    }

    @Override
    public String said() {
        return village.said() + System.lineSeparator() + road.said();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        village.drawn(pass, camera);
        road.drawn(pass, camera);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        village.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        road.close();
        village.close();
    }
}
