package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;

/** A thing's own shape where it is one solid made of several beside each other. */
public record Mass(Several form) implements Massed, Scalar {

    @Override
    public List<Umbrella> solids() {
        return List.of(new Plain(form.bounds(), form));
    }
}
