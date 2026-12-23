package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Existences;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.towers.core.Attached;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.Where;

import java.util.List;
import java.util.Map;

/** One house given so much, asked of itself and of what is attached to it. */
record Asked(House house, Map<Attribute, ValueObject> given) {

    private Existence existence() {
        return house.existence("a house", given);
    }

    private Existences existences() {
        return new Matrix(new Tower(), List.of(new Matrix.Stood(existence(), "houses", "a house", 0, 0)))
                .existences(house);
    }

    private <V extends ValueObject> V of(final Id id, final Attribute attribute, final Class<V> as) {
        final Ask ask = new Ask(id, attribute);
        final Resolved resolved = new Resolver(new Plan(house.all()), existences()).resolved(List.of(ask));
        return resolved.value(ask, as).orElseThrow(() -> new IllegalStateException(String.join("; ", resolved
                .problems())));
    }

    /** What it says of itself. */
    <V extends ValueObject> V own(final Attribute attribute, final Class<V> as) {
        return of(existence().id(), attribute, as);
    }

    List<Attached> attached() {
        return own(house.attached(), Attachments.class).all();
    }

    Tiled tiles() {
        final Enclosure roof = new Enclosure(house, Part.ROOF);
        return of(roof.id(existence().id(), attached().getLast().name()), roof.tiles(), Tiled.class);
    }

    /** What the part at {@code where} is made of, in its own frame. */
    Fabric fabric(final Part part, final Where where) {
        final Enclosure kind = new Enclosure(house, part);
        return of(kind.id(existence().id(), part.named(where)), kind.fabric(), Fabric.class);
    }

    Coursing coursing() {
        return own(house.coursing(), Coursing.class);
    }

    Roofline line() {
        return new Roofline(own(house.skeleton(), Skeleton.class), own(house.frame(), Framed.class), own(house.roof(),
                Gable.class));
    }
}
