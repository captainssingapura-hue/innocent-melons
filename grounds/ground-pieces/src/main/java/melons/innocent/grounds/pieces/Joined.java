package melons.innocent.grounds.pieces;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.Comparator;
import java.util.List;

/**
 * Several places as one, each standing somewhere in it, each as it is by itself: what stands on one casts its shadow on
 * another. Things are placed as the eye has them, so one that stands so far off is drawn for an eye as far the other
 * way. The places are whoever's they were, and are not closed with this.
 */
public record Joined(List<Part> parts) implements Place {

    /**
     * One of them.
     *
     * @param place  the place
     * @param stands where its middle is
     * @param rim    what hides those of its cut sides that are the whole's own rim
     */
    public record Part(Place place, Vec3 stands, CutSide rim) {

        private Camera seen(final Camera camera) {
            return new Camera(camera.eye().minus(stands), camera.right(), camera.up(), camera.ahead(), camera
                    .fieldOfView(), camera.near());
        }

        private double off(final Camera camera) {
            return camera.eye().minus(stands).length();
        }
    }

    public Joined {
        parts = List.copyOf(parts);
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public boolean settled() {
        return parts.stream().allMatch(part -> part.place().settled());
    }

    @Override
    public void readied(final Camera camera) {
        parts.forEach(part -> part.place().readied(part.seen(camera)));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        parts.forEach(part -> part.place().drawn(pass, part.seen(camera)));
    }

    /** What of them is seen through, the furthest one's first. */
    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        parts.stream().sorted(Comparator.comparingDouble((Part part) -> part.off(camera)).reversed()).forEach(
                part -> part.place().seenThrough(pass, part.seen(camera)));
    }

    /** What hides the whole's rim, for whoever counts what it covers. */
    public void rim(final Pass pass, final Camera camera) {
        parts.forEach(part -> part.rim().drawn(pass, part.seen(camera)));
    }

    @Override
    public void close() {
        // each is closed by whoever made it
    }
}
