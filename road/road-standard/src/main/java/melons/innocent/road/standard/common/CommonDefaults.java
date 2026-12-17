package melons.innocent.road.standard.common;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.standard.defaults.Common;

import java.util.List;
import java.util.Optional;

/**
 * What the common standard has along any road of which nobody says anything nearer. What builds roads chooses nothing:
 * it is all here.
 */
public record CommonDefaults() implements StatelessFunctionalObject {

    /** What stands along each edge: a rail on posts in the earth, and concrete where there is concrete to stand on. */
    public Common<BarrierType> barriers() {
        return new Common<>(BarrierType.RAIL, BarrierType.CONCRETE, BarrierType.CONCRETE, BarrierType.CONCRETE);
    }

    /** What is on the ground between it and the other way: grass, on as much or as little as there is. */
    public Common<Padding> paddings() {
        final Padding none = new Padding("none", List.of());
        return new Common<>(new Padding("grass", List.of(new Padding.Layer(Padding.Cover.GRASS, 0, 0, true))), none,
                none, none);
    }

    /** What its walls are lined with: nothing, they are as they were built. */
    public Common<Optional<Lining>> linings() {
        return new Common<>(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }
}
