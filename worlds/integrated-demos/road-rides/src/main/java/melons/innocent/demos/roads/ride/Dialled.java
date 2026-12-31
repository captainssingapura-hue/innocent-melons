package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import melons.innocent.core.motion.Motion;

/**
 * A place as it is, with lists of the ride's own before its own in the walk's window: how the rider is covered, which a
 * walk asks only of its place. Everything else is the place's, passed on as it is.
 *
 * @param place the place
 * @param more  the ride's own lists
 * @param last  and those after its own, where no run kept before there were any has another in their stead
 */
record Dialled(Place place, List<Dial> more, List<Dial> last) implements Place {

    /** With none after its own. */
    Dialled(final Place place, final List<Dial> more) {
        this(place, more, List.of());
    }

    @Override
    public Obstacles inTheWay() {
        return place.inTheWay();
    }

    @Override
    public boolean onTheFlat() {
        return place.onTheFlat();
    }

    @Override
    public void readied(final Camera camera) {
        place.readied(camera);
    }

    @Override
    public void begun(final Camera camera) {
        place.begun(camera);
    }

    @Override
    public void loaded(final Camera camera) {
        place.loaded(camera);
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> all = new ArrayList<>(more);
        all.addAll(place.dials());
        all.addAll(last);
        return all;
    }

    @Override
    public void moving(final Motion observer) {
        place.moving(observer);
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return place.rearranged();
    }

    @Override
    public boolean settled() {
        return place.settled();
    }

    @Override
    public List<Lamp> lights() {
        return place.lights();
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        place.laidOver(pass, camera);
    }

    @Override
    public String said() {
        return place.said();
    }

    @Override
    public boolean apart() {
        return place.apart();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        place.drawn(pass, camera);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        place.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        place.close();
    }
}
