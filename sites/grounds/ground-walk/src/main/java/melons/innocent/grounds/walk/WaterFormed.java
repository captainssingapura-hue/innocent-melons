package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

/**
 * Still water as a mesh round its middle, each point of it saying how deep the land lies under it. No card is asked, so
 * it may be made on any thread.
 *
 * @param water the water
 */
public record WaterFormed(Still.Lying water) {

    public Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Vec3 up = new Vec3(0, 1, 0);
        for (final Still.Wet wet : water.pieces()) {
            int first = -1;
            for (int corner = 0; corner < wet.corners().size(); corner++) {
                final Spot at = wet.corners().get(corner).minus(water.middle());
                final int point = forming.point(new Vec3(at.across(), at.up(), at.along()), up, new Vec3(at.across(), at
                        .along(), wet.deep().get(corner)));
                first = corner == 0 ? point : first;
            }
            for (int corner = 1; corner + 1 < wet.corners().size(); corner++) {
                forming.faced(first, first + corner, first + corner + 1);
            }
        }
        return forming.formed();
    }
}
