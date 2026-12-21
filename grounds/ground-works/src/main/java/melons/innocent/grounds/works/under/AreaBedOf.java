package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.grounds.core.Area;

import java.util.List;

/** A formation's surface, from what is stated of it and from what it asks of the thing it supports. */
record AreaBedOf(Attribute stated, Attribute supported, List<Attribute> undersides) implements Derivation {

    @Override
    public String name() {
        return "the surface of a formation";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(stated, supported)), new Undersides(0, 1, undersides));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new AreaBed((Formation) told.all(0, ValueObject.class).getFirst(), told.all(1, Area.class).getFirst())
                .surface();
    }
}
