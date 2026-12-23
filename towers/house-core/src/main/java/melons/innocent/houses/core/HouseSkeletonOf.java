package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * The lines a house's frame stands on, from its bays, its storeys and what its frame is of: a line between every two
 * bays and at each end, its front and its back, and the line under its ridge where its frame has posts there. The last
 * level is the top of the tie beams its roof stands on. It has no core.
 */
public record HouseSkeletonOf(Attribute bays, Attribute floors, Attribute frame) implements Derivation {

    @Override
    public String name() {
        return "the skeleton of a house";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(bays, floors, frame)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Bays laid = (Bays) given.get(0);
        final Floors high = (Floors) given.get(1);
        final List<Double> across = new ArrayList<>();
        for (int line = 0; line <= laid.count(); line++) {
            across.add((line - laid.count() / 2.0) * laid.bay());
        }
        final List<Double> levels = new ArrayList<>();
        for (int level = 0; level <= high.count(); level++) {
            levels.add(level * high.high());
        }
        final double deep = laid.deep() / 2;
        return new Skeleton(across, ((Framed) given.get(2)).ridged() ? List.of(-deep, 0.0, deep)
                : List.of(-deep, deep), levels, new Bounds(new Spot(0, 0, 0), new Spot(0, 0, 0)));
    }
}
