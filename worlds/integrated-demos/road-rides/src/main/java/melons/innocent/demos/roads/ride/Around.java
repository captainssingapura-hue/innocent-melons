package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import java.util.function.Supplier;
import melons.innocent.core.collision.Nearby;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Round;
import melons.innocent.core.offroad.Solids;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Touching;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.physics.existences.Conditions;

/**
 * What is round a vehicle, gathered for its engine a tick at a time from a scene: every solid it may reach in the tick,
 * the land known from all that stands on it, and how its tyres hold on what each is made of, dry; on what does not
 * say, as on concrete. For one vehicle, on one thread: what is round it is asked of the scene as it comes to more.
 */
final class Around {

    /** How much further than it can come is gathered, in metres. */
    private static final double MORE = 0.3;
    private static final double CM = 100;

    private final Nearby nearby = new Nearby(any -> true);
    private final Supplier<Scene> scene;
    private final Touching touching;
    private final Node tyre;

    /** In {@code scene} as it is each time, its tyres being {@code tyre} and holding as {@code touching} says. */
    Around(final Supplier<Scene> scene, final Touching touching, final Node tyre) {
        this.scene = scene;
        this.touching = touching;
        this.tyre = tyre;
    }

    /** For the next tick of {@code now}, {@code seconds} long. */
    Round of(final Rough now, final double seconds) {
        final Scene here = scene.get();
        final Bounds box = new Bounds(now.moves().at().times(CM), (now.build().reach() + now.moves().goes().length()
                * seconds + MORE) * CM);
        return new Solids(here, nearby.solids(here, box), box, Stacked.LAND::equals, of -> touching.hold(tyre, of
                .orElseGet(Materials.Concrete::new), new Conditions.Dry()));
    }
}
