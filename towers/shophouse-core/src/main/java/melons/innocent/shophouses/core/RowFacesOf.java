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
 * The faces of a row of shop houses: every piece it is raised of, each in what it is made of, and its shops' names.
 */
public record RowFacesOf(Attribute skeleton, Attribute arcade, Attribute front, Attribute upper, Attribute finish,
                         Attribute signs, Attribute fronts) implements Derivation {

    @Override
    public String name() {
        return "the faces of a row of shop houses";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, arcade, front, upper, finish, signs, fronts)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Raised((Skeleton) given.get(0), (Arcade) given.get(1), (Shopfront) given.get(2),
                (Upper) given.get(3), (Finish) given.get(4), (Signs) given.get(5), (Fronts) given.get(6)).faces();
    }
}
