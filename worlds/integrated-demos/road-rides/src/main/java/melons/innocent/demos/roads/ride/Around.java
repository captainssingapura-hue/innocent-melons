package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import java.util.function.Supplier;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Round;
import melons.innocent.core.offroad.Solids;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Touching;
import melons.innocent.physics.existences.Conditions;

/**
 * What is round a vehicle, gathered for its engine a tick at a time from a scene: every solid it may reach in the tick,
 * and how its tyres hold on what each is made of, dry; on what does not say, as on concrete.
 *
 * @param scene    the scene, as it is each time
 * @param touching how well one thing holds on another
 * @param tyre     what its tyres are
 */
record Around(Supplier<Scene> scene, Touching touching, Node tyre) {

    /** How much further than it can come is gathered, in metres. */
    private static final double MORE = 0.3;

    /** For the next tick of {@code now}, {@code seconds} long. */
    Round of(final Rough now, final double seconds) {
        return new Solids(scene.get(), now.moves().at(), now.build().reach() + now.moves().goes().length() * seconds
                + MORE, of -> touching.hold(tyre, of.orElseGet(Materials.Concrete::new), new Conditions.Dry()));
    }
}
