package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/** A tower's skeleton, from its footprint, its storeys and its core. */
public record SkeletonOf(Attribute footprint, Attribute storeys, Attribute core) implements Derivation {

    @Override
    public String name() {
        return "the skeleton of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(footprint, storeys, core)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Footprint over = (Footprint) given.get(0);
        final Storeys high = (Storeys) given.get(1);
        final CoreSize heart = (CoreSize) given.get(2);
        if (heart.wide() > (over.across() - 2) * over.bay() || heart.deep() > (over.along() - 2) * over.bay()) {
            throw new IllegalArgumentException("a core of " + heart + " leaves no bay round it");
        }
        final List<Double> levels = new ArrayList<>(List.of(0.0));
        for (int storey = 0; storey < high.count(); storey++) {
            levels.add(levels.getLast() + (storey == 0 ? high.ground() : high.typical()));
        }
        return new Skeleton(lines(over.across(), over.bay()), lines(over.along(), over.bay()), levels, new Bounds(
                new Spot(-heart.wide() / 2, 0, -heart.deep() / 2), new Spot(heart.wide() / 2, 0, heart.deep() / 2)));
    }

    private List<Double> lines(final int bays, final double bay) {
        final List<Double> lines = new ArrayList<>();
        for (int line = 0; line <= bays; line++) {
            lines.add((line - bays / 2.0) * bay);
        }
        return lines;
    }
}
