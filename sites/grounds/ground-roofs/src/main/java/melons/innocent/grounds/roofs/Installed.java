package melons.innocent.grounds.roofs;

import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Meshed;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Within;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.walk.Stand;

import java.util.List;
import java.util.function.Supplier;

/**
 * A fixture of made ground installed on the roof of one of a base's towers, wherever that stands: the roof offers a
 * clear room, the fixture is a box, and the two meet in the scene and nowhere else. The tower is composed on the base
 * as any is and is told nothing of it.
 *
 * @param fixtures the fixture, worked out, the first and only one of them
 * @param tower    the tower alone, worked out, for how large its roof is and how high
 */
public record Installed(melons.innocent.grounds.walk.Laid fixtures, Stand tower) implements Besides {

    /** How far in from a roof's edge its clear room begins, and how high the room is. */
    private static final double EDGE = 60;
    private static final double HEADROOM = 3_000;

    /** What the fixture is called in the scene. */
    public String name() {
        return fixtures.stood().getFirst().existence().id().address();
    }

    /** The installing of it. */
    public Install install() {
        final Matrix.Stood on = tower.matrix().stood().getFirst();
        final Skeleton skeleton = tower.skeleton(on);
        final double top = skeleton.levels().getLast();
        return new Install(name(), fixtures.umbrella(fixtures.stood().getFirst()), fixtures.box(fixtures.stood()
                .getFirst()), new Path(tower.name(on)), new Bounds(new Spot(-skeleton.wide() + EDGE, top, -skeleton
                        .deep() + EDGE), new Spot(skeleton.wide() - EDGE, top + HEADROOM, skeleton.deep() - EDGE)));
    }

    @Override
    public Changes into(final Changes changes) {
        fixtures.fits(fixtures.moves());
        return install().into(changes.scene(), 0, 0).changes();
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        try {
            return new Drawn(card, laid, around, this, scene);
        } catch (final RuntimeException refused) {
            around.close();
            throw refused;
        }
    }

    /** It on the card, in a place: a mesh of its own, wherever the scene has it. */
    private static final class Drawn extends Within {

        private final Laid laid;
        private final Path path;
        private final Supplier<Scene> scene;
        private final Looks looks;
        private Whole whole;
        private Copies copies;

        private Drawn(final Card card, final Laid laid, final Place around, final Installed installed,
                      final Supplier<Scene> scene) {
            super(around);
            this.laid = laid;
            this.scene = scene;
            this.path = new Path(installed.name());
            this.looks = new Looks(card, laid);
            try {
                whole = new Whole(card, laid, new Meshed(looks, new Surfaced()).pieces(installed.fixtures().faces(
                        installed.fixtures().stood().getFirst())));
                copies = card.copies(laid, 1);
            } catch (final RuntimeException refused) {
                gone();
                throw refused;
            }
        }

        @Override
        public void begun(final Camera camera) {
            super.begun(camera);
            copies.filled(List.of(laid.copied(new Standing(scene.get().frame(path)).matrix())));
        }

        @Override
        public void drawn(final Pass pass, final Camera camera) {
            super.drawn(pass, camera);
            whole.drawn(pass, camera, copies);
        }

        @Override
        public void seenThrough(final Pass pass, final Camera camera) {
            super.seenThrough(pass, camera);
            whole.seenThrough(pass, camera, copies);
        }

        private void gone() {
            if (copies != null) {
                copies.close();
            }
            if (whole != null) {
                whole.close();
            }
            looks.close();
        }

        @Override
        public void close() {
            gone();
            super.close();
        }
    }
}
