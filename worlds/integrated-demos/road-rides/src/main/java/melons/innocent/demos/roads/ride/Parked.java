package melons.innocent.demos.roads.ride;

import java.util.Optional;

import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;

/**
 * The machines that stand where they were left, as things of the scene: so a figure is stopped by one as by a wall, and
 * another machine runs into it. One that goes, or that someone is in, is not among them: it is what goes about, and is
 * looked at against all that stands.
 *
 * @param setting the scene they stand in
 */
record Parked(InScene setting) {

    /** Has {@code mount} in the scene where it stands, if it {@code stands}, and else not in it. */
    void told(final Mount mount, final boolean stands) {
        final Scene scene = setting.scene();
        final boolean there = scene.things().containsKey(mount.name());
        if (!stands) {
            if (there) {
                setting.become(scene.changes().gone(mount.name()).scene());
            }
            return;
        }
        final Frame at = mount.lies();
        if (Optional.ofNullable(scene.things().get(mount.name())).filter(thing -> thing.attached().stands().equals(at))
                .isPresent()) {
            return;
        }
        // anew each time: what one draws may stand to it otherwise than it did
        final Changes changes = there ? scene.changes().gone(mount.name()) : scene.changes();
        setting.become(changes.rooted(mount.name(), mount.standing(), at).scene());
    }
}
