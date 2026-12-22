package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Skeleton;

import java.util.List;

/**
 * The faces of a row of shop houses, as it makes them: every piece of the structure it is raised of, and its own front
 * to every unit, each in what it is made of; the fronts of those a tenant fits out are left out over this, as for every
 * building. Nothing that is let in it is among them.
 */
public record RowFacesOf(Attribute skeleton, Attribute arcade, Attribute finish, Attribute walls, Attribute open)
        implements Derivation {

    @Override
    public String name() {
        return "the faces of a row of shop houses";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, arcade, finish, walls, open)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Raised(new Bays((Skeleton) given.get(0), (Arcade) given.get(1)), (Finish) given.get(2), (Walls)
                given.get(3), (Open) given.get(4)).faces();
    }
}
