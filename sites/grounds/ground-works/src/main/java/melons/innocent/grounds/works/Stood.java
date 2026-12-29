package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Underfoot;
import melons.innocent.core.touch.Touching;
import melons.innocent.physics.existences.Contacts;

import java.util.Optional;

/**
 * What is said of the ground that somebody is on: what it is made of, which thing that is, and how well it holds.
 *
 * @param scene    where it is
 * @param touching how each thing holds on each
 * @param state    the state the ground is in: dry, or wet, or icy
 */
record Stood(Scene scene, Touching touching, Node state) {

    /** In a line for what it is and a line for how it holds; what does not say what it is made of holds as concrete. */
    String at(final Spot feet) {
        return new Underfoot(scene).at(feet).map(on -> "On " + on.of().map(this::called).orElse("nothing known") + ": "
                + on.path().thing() + holds(on.of())).orElse("On nothing");
    }

    private String called(final Node of) {
        return of.name().replace('-', ' ');
    }

    private String holds(final Optional<Node> of) {
        final Node on = of.orElse(new Materials.Concrete());
        return "\nHolds, " + state.name() + ", of what dry asphalt does: a road tyre " + share(
                new Contacts.RoadTyre(), on)
                + ", an off-road tyre " + share(new Contacts.OffRoadTyre(), on) + ", a shoe " + share(
                        new Contacts.Shoe(), on);
    }

    private String share(final Node touches, final Node on) {
        return Math.round(100 * touching.hold(touches, on, state).grip()) + "%";
    }
}
