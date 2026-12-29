package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.walk.GrowthDrawn;

/** What grows on a land, thing by thing, as a part of it. */
record Growth(GrowthDrawn growth) implements Drawn {

    @Override
    public String said() {
        return growth.grown() == 0 ? "drawn with the land" : growth.grown() + " trees and patches";
    }

    @Override
    public void readied(final Camera camera) {
        growth.readied(camera);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        growth.drawn(pass, camera);
    }

    @Override
    public void close() {
        growth.close();
    }
}
