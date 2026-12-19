package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.shophouses.core.Signs;

import java.util.List;

/**
 * The faces of a tenancy's fit-out: every piece it builds within its room, from its own attributes alone; it reads
 * no other existence, the building it is in least of all.
 */
public record TenancyFacesOf(Attribute room, Attribute kept, Attribute levels, Attribute front, Attribute stair,
                             Attribute sign, Attribute fitout) implements Derivation {

    @Override
    public String name() {
        return "the faces of a tenancy's fit-out";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(room, kept, levels, front, stair, sign, fitout)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Renovation((Room) given.get(0), (Kept) given.get(1), (Levels) given.get(2), (Front) given.get(3),
                (Stair) given.get(4), (Signs.Board) given.get(5), (Fitout) given.get(6)).faces();
    }
}
