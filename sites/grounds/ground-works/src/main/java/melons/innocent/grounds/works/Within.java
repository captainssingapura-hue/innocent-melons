package melons.innocent.grounds.works;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * A place with something more in it: as the place it is put round in everything, and closed with it, but for what
 * whoever extends this draws and says besides.
 */
public abstract class Within implements Place {

    private final Place around;

    protected Within(final Place around) {
        this.around = around;
    }

    @Override
    public Obstacles inTheWay() {
        return around.inTheWay();
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return around.rearranged();
    }

    @Override
    public boolean onTheFlat() {
        return around.onTheFlat();
    }

    @Override
    public boolean apart() {
        return around.apart();
    }

    @Override
    public boolean settled() {
        return around.settled();
    }

    @Override
    public List<Dial> dials() {
        return around.dials();
    }

    @Override
    public List<Lamp> lights() {
        return around.lights();
    }

    @Override
    public void moving(final Motion observer) {
        around.moving(observer);
    }

    @Override
    public String said() {
        return around.said();
    }

    /** Both parts of it: whatever is within a place says of either what is its own, and nothing of the whole. */
    @Override
    public final void readied(final Camera camera) {
        begun(camera);
        loaded(camera);
    }

    @Override
    public void begun(final Camera camera) {
        around.begun(camera);
    }

    @Override
    public void loaded(final Camera camera) {
        around.loaded(camera);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        around.drawn(pass, camera);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        around.seenThrough(pass, camera);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        around.laidOver(pass, camera);
    }

    @Override
    public void close() {
        around.close();
    }
}
