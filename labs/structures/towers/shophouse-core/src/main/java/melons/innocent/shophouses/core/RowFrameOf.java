package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.List;

/**
 * The lines a row of shop houses stands on, from how it is laid out and how many storeys it has: a shear wall's
 * line between every two shops and at each end, its front and its back, and the level of every floor. It has no
 * core.
 */
public record RowFrameOf(Attribute row, Attribute storeys) implements Derivation {

    @Override
    public String name() {
        return "the frame of a row of shop houses";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(row, storeys)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Row laid = (Row) given.get(0);
        final Storeys high = (Storeys) given.get(1);
        if (laid.bays() < 1 || high.count() < 1) {
            throw new IllegalArgumentException("a row has a shop and a storey at the least, not " + laid + ", " + high);
        }
        final List<Double> across = new ArrayList<>();
        for (int line = 0; line <= laid.bays(); line++) {
            across.add((line - laid.bays() / 2.0) * laid.bay());
        }
        final List<Double> levels = new ArrayList<>(List.of(0.0));
        for (int storey = 0; storey < high.count(); storey++) {
            levels.add(levels.getLast() + (storey == 0 ? high.ground() : high.typical()));
        }
        return new Skeleton(across, List.of(-laid.deep() / 2, laid.deep() / 2), levels, new Bounds(new Spot(0, 0, 0),
                new Spot(0, 0, 0)));
    }
}
