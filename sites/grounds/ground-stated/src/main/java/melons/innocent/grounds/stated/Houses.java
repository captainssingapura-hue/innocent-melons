package melons.innocent.grounds.stated;

import java.util.List;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.walk.HousesDrawn;

/** A land's stand-in houses as a part of it. */
record Houses(HousesDrawn houses, List<Housed> all) implements Drawn {

    @Override
    public String said() {
        return houses.houses() + " houses";
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        houses.drawn(pass, camera);
    }

    @Override
    public void close() {
        houses.close();
    }
}
